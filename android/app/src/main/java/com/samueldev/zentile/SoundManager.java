package com.samueldev.zentile;

import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.MediaPlayer;
import android.net.Uri;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import java.util.Locale;

public class SoundManager implements TextToSpeech.OnInitListener {

    private static final String TAG = "SoundManager";
    private static SoundManager instance;

    private boolean soundEnabled = true;
    private boolean musicEnabled = true;
    private boolean voiceEnabled = true;

    private MediaPlayer bgmPlayer;
    private int currentTrackIndex = 0;

    private TextToSpeech tts;
    private boolean ttsInitialized = false;

    private static final String[] ZEN_TRACKS = {
        "https://assets.mixkit.co/music/preview/mixkit-serene-view-443.mp3",
        "https://assets.mixkit.co/music/preview/mixkit-zen-meditation-432.mp3",
        "https://assets.mixkit.co/music/preview/mixkit-the-zen-meditation-ambient-169.mp3"
    };

    private SoundManager(Context context) {
        // NOTE: SoundPool.load() does NOT support HTTP URLs.
        // All SFX are generated via synth tones (no network needed).
        // BGM is streamed via MediaPlayer which does support HTTP.
        setupBGM(context);
        tts = new TextToSpeech(context.getApplicationContext(), this);
    }

    public static synchronized SoundManager getInstance(Context context) {
        if (instance == null) {
            instance = new SoundManager(context.getApplicationContext());
        }
        return instance;
    }

    private void setupBGM(Context context) {
        try {
            bgmPlayer = new MediaPlayer();
            bgmPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
            bgmPlayer.setVolume(0.15f, 0.15f);

            bgmPlayer.setOnCompletionListener(mp -> {
                currentTrackIndex = (currentTrackIndex + 1) % ZEN_TRACKS.length;
                playNextBGMTrack(context);
            });

            bgmPlayer.setOnErrorListener((mp, what, extra) -> {
                Log.w(TAG, "BGM Player error: " + what + ", trying next track");
                currentTrackIndex = (currentTrackIndex + 1) % ZEN_TRACKS.length;
                playNextBGMTrack(context);
                return true;
            });

            playNextBGMTrack(context);
        } catch (Exception e) {
            Log.e(TAG, "Failed to set up BGM player", e);
        }
    }

    private void playNextBGMTrack(Context context) {
        if (!musicEnabled || bgmPlayer == null) return;
        try {
            bgmPlayer.reset();
            bgmPlayer.setDataSource(context, Uri.parse(ZEN_TRACKS[currentTrackIndex]));
            bgmPlayer.prepareAsync();
            bgmPlayer.setOnPreparedListener(mp -> {
                if (musicEnabled && bgmPlayer != null) {
                    bgmPlayer.start();
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Failed to load BGM track: " + ZEN_TRACKS[currentTrackIndex], e);
        }
    }

    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
    }

    public void setMusicEnabled(boolean enabled, Context context) {
        this.musicEnabled = enabled;
        if (bgmPlayer != null) {
            if (enabled) {
                if (!bgmPlayer.isPlaying()) {
                    playNextBGMTrack(context);
                }
            } else {
                if (bgmPlayer.isPlaying()) {
                    bgmPlayer.pause();
                }
            }
        }
    }

    public void setVoiceEnabled(boolean enabled) {
        this.voiceEnabled = enabled;
    }

    public void play(String key) {
        if (!soundEnabled) return;
        // SoundPool doesn't support HTTP URLs — use procedural synth tones
        synthTone(key);
    }

    public void speak(String text) {
        if (!voiceEnabled || !ttsInitialized || tts == null) return;
        try {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "zen-tile-tts");
        } catch (Exception e) {
            Log.e(TAG, "TTS speaking failed", e);
        }
    }

    // Procedural audio synthesis — generates all SFX with no network dependency
    private void synthTone(String key) {
        new Thread(() -> {
            try {
                int sampleRate = 44100;
                double duration = 0.15;
                if ("win".equals(key))   duration = 0.6;
                else if ("lose".equals(key)) duration = 0.5;
                else if ("match".equals(key)) duration = 0.2;

                int numSamples = (int) (duration * sampleRate);
                short[] buffer = new short[numSamples];

                if ("click".equals(key) || "buy".equals(key)) {
                    double startFreq = "buy".equals(key) ? 1200.0 : 800.0;
                    double endFreq   = "buy".equals(key) ?  600.0 : 400.0;
                    for (int i = 0; i < numSamples; ++i) {
                        double t    = (double) i / sampleRate;
                        double freq = startFreq + (endFreq - startFreq) * (t / duration);
                        buffer[i]   = (short) (Math.sin(2 * Math.PI * freq * t) * 32767.0 * 0.2);
                    }
                } else if ("match".equals(key)) {
                    double startFreq = 400.0, endFreq = 800.0;
                    for (int i = 0; i < numSamples; ++i) {
                        double t    = (double) i / sampleRate;
                        double freq = startFreq + (endFreq - startFreq) * (t / duration);
                        double angle    = 2 * Math.PI * freq * t;
                        double triValue = (2.0 / Math.PI) * Math.asin(Math.sin(angle));
                        buffer[i]   = (short) (triValue * 32767.0 * 0.55);
                    }
                } else if ("lose".equals(key)) {
                    double startFreq = 200.0, endFreq = 50.0;
                    for (int i = 0; i < numSamples; ++i) {
                        double t    = (double) i / sampleRate;
                        double freq = startFreq + (endFreq - startFreq) * (t / duration);
                        double saw  = 2.0 * (t * freq - Math.floor(t * freq + 0.5));
                        buffer[i]   = (short) (saw * 32767.0 * 0.15);
                    }
                } else if ("win".equals(key)) {
                    double[] freqs = {440.0, 554.37, 659.25, 880.0};
                    for (int i = 0; i < numSamples; ++i) {
                        double t = (double) i / sampleRate;
                        double signal = 0.0;
                        int voices = 0;
                        for (int fIdx = 0; fIdx < freqs.length; fIdx++) {
                            double offset = fIdx * 0.1;
                            if (t >= offset) {
                                signal += Math.sin(2 * Math.PI * freqs[fIdx] * (t - offset))
                                        * Math.exp(-3.0 * (t - offset));
                                voices++;
                            }
                        }
                        if (voices > 0) signal /= voices;
                        buffer[i] = (short) (signal * 32767.0 * 0.2);
                    }
                }

                int minBuf = AudioTrack.getMinBufferSize(
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT);
                int bufSize = Math.max(numSamples * 2, minBuf);

                AudioTrack track = new AudioTrack(
                        AudioManager.STREAM_MUSIC,
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        bufSize,
                        AudioTrack.MODE_STATIC);
                track.write(buffer, 0, numSamples);
                track.play();
                Thread.sleep((long) (duration * 1000 + 100));
                track.stop();
                track.release();
            } catch (Exception e) {
                Log.w(TAG, "Synth tone failed for: " + key, e);
            }
        }).start();
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int result = tts.setLanguage(Locale.US);
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e(TAG, "TTS language not supported");
            } else {
                tts.setPitch(0.8f);
                tts.setSpeechRate(1.2f);
                ttsInitialized = true;
            }
        } else {
            Log.e(TAG, "TTS initialization failed");
        }
    }

    public void release() {
        if (bgmPlayer != null) {
            bgmPlayer.release();
            bgmPlayer = null;
        }
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
        }
    }
}
