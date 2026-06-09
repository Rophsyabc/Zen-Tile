package com.samueldev.zentile;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.FullScreenContentCallback;
import android.util.Log;

public class MainActivity extends AppCompatActivity implements GameEngine.GameListener {

    private GameEngine engine;
    private GameView gameView;
    private ConfettiView confettiView;
    private SoundManager soundManager;
    private HapticManager hapticManager;

    private TextView coinsText;
    private TextView levelTitle;
    private TextView difficultyBadge;
    private TextView comboBadge;
    private TextView streakText;
    private View progressBar;
    private View streakContainer;
    private LinearLayout collectorBar;
    private ImageView backgroundImage;

    // AdMob Variables
    private AdView adView;
    private InterstitialAd mInterstitialAd;
    private RewardedAd mRewardedAd;

    private ImageButton btnMap;
    private ImageButton btnHelp;
    private ImageButton btnSettings;
    private ImageButton btnUndo;
    private ImageButton btnHint;
    private ImageButton btnShuffle;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Runnable hintClearRunnable;

    private boolean settingsSound = true;
    private boolean settingsMusic = true;
    private boolean settingsHaptics = false;

    static final String[] BACKGROUNDS = {
        "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&q=80&w=1200",
        "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&q=80&w=1200",
        "https://images.unsplash.com/photo-1501854140801-50d01698950b?auto=format&fit=crop&q=80&w=1200",
        "https://images.unsplash.com/photo-1441974231531-c6227db76b6e?auto=format&fit=crop&q=80&w=1200",
        "https://images.unsplash.com/photo-1447752875215-b2761acb3c5d?auto=format&fit=crop&q=80&w=1200",
        "https://images.unsplash.com/photo-1472214222541-d510753a8707?auto=format&fit=crop&q=80&w=1200",
        "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&q=80&w=1200",
        "https://images.unsplash.com/photo-1513836279014-a89f7a76ae86?auto=format&fit=crop&q=80&w=1200",
        "https://images.unsplash.com/photo-1469474968028-56623f02e42e?auto=format&fit=crop&q=80&w=1200",
        "https://images.unsplash.com/photo-1475924156734-496f6cac6ec1?auto=format&fit=crop&q=80&w=1200",
        "https://images.unsplash.com/photo-1465146344425-f00d5f5c8f07?auto=format&fit=crop&q=80&w=1200",
        "https://images.unsplash.com/photo-1470240731273-7821a6eeb6bd?auto=format&fit=crop&q=80&w=1200",
        "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&q=80&w=1200",
        "https://images.unsplash.com/photo-1504198453319-5ce911bafcde?auto=format&fit=crop&q=80&w=1200",
        "https://images.unsplash.com/photo-1518495973542-4542c06a5843?auto=format&fit=crop&q=80&w=1200",
        "https://images.unsplash.com/photo-1433832597046-4f10e10ac764?auto=format&fit=crop&q=80&w=1200"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Make activity immersive fullscreen
        applyImmersiveMode();

        // Initialize Managers
        soundManager = SoundManager.getInstance(this);
        hapticManager = HapticManager.getInstance(this);

        // Load Settings
        SharedPreferences prefs = getSharedPreferences("zen-tile-prefs", MODE_PRIVATE);
        settingsSound = prefs.getBoolean("settings_sound", true);
        settingsMusic = prefs.getBoolean("settings_music", true);
        settingsHaptics = prefs.getBoolean("settings_haptics", false);

        soundManager.setSoundEnabled(settingsSound);
        soundManager.setMusicEnabled(settingsMusic, this);
        hapticManager.setHapticsEnabled(settingsHaptics);

        // Find views
        backgroundImage = findViewById(R.id.backgroundImage);
        coinsText = findViewById(R.id.coinsText);
        levelTitle = findViewById(R.id.levelTitle);
        difficultyBadge = findViewById(R.id.difficultyBadge);
        comboBadge = findViewById(R.id.comboBadge);
        streakText = findViewById(R.id.streakText);
        progressBar = findViewById(R.id.progressBar);
        streakContainer = findViewById(R.id.streakContainer);
        collectorBar = findViewById(R.id.collectorBar);
        gameView = findViewById(R.id.gameView);
        confettiView = findViewById(R.id.confettiView);

        btnMap = findViewById(R.id.btnMap);
        btnHelp = findViewById(R.id.btnHelp);
        btnSettings = findViewById(R.id.btnSettings);
        btnUndo = findViewById(R.id.btnUndo);
        btnHint = findViewById(R.id.btnHint);
        btnShuffle = findViewById(R.id.btnShuffle);

        // Initialize Game Engine
        engine = new GameEngine();
        engine.addListener(this);
        engine.loadGameStateFromPrefs(this);

        // Set up View
        gameView.setEngine(engine);
        gameView.setTileClickListener(new GameView.TileClickListener() {
            @Override
            public void onTileClicked(Tile tile) {
                engine.selectTile(tile);
            }
        });

        // Initialize board slots
        setupCollectorSlots();

        // Set up Button Click Listeners
        btnMap.setOnClickListener(v -> showSagaMap());
        btnHelp.setOnClickListener(v -> showHelpDialog());
        btnSettings.setOnClickListener(v -> showSettingsDialog());
        btnUndo.setOnClickListener(v -> engine.handleUndo());
        btnHint.setOnClickListener(v -> handleHintClick());
        btnShuffle.setOnClickListener(v -> {
            engine.handleShuffle();
            gameView.invalidate();
        });

        // Setup Daily Challenge check
        int todaySeed = getDailySeed();
        engine.checkDailyStreak(todaySeed);

        // Initialize Level
        engine.initLevel(engine.getLevel(), false, this);
        updateUI();

        // Initialize AdMob
        initAdMob();
    }

    private void applyImmersiveMode() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            applyImmersiveMode();
        }
    }

    private void setupCollectorSlots() {
        collectorBar.removeAllViews();
        float density = getResources().getDisplayMetrics().density;
        float screenWidthPx = getResources().getDisplayMetrics().widthPixels;
        float screenWidthDp = screenWidthPx / density;
        
        // Subtract horizontal padding and margins: 
        // 32dp (header padding) + 16dp (collectorBar padding) + 28dp (margins) = 76dp
        float availableWidthDp = screenWidthDp - 76f;
        float calculatedWidthDp = availableWidthDp / 7f;
        
        // Cap the slot width to a maximum of 48dp and minimum of 32dp
        float widthDp = Math.min(calculatedWidthDp, 48f);
        widthDp = Math.max(widthDp, 32f);
        
        // Aspect ratio: width : height = 48 : 56 => height = width * 56 / 48
        float heightDp = widthDp * 56f / 48f;
        
        int width = (int) (widthDp * density);
        int height = (int) (heightDp * density);
        int margin = (int) (2 * density);
        float emojiTextSizeSp = Math.max(14f, Math.min(24f, 24f * (widthDp / 48f)));

        for (int i = 0; i < 7; i++) {
            FrameLayout slot = new FrameLayout(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, height);
            params.setMargins(margin, margin, margin, margin);
            slot.setLayoutParams(params);
            slot.setBackgroundResource(R.drawable.bg_collector_slot);

            TextView emojiTv = new TextView(this);
            FrameLayout.LayoutParams tvParams = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
            tvParams.gravity = android.view.Gravity.CENTER;
            emojiTv.setLayoutParams(tvParams);
            emojiTv.setTextSize(emojiTextSizeSp);
            emojiTv.setTextColor(Color.BLACK);
            emojiTv.setVisibility(View.GONE);

            slot.addView(emojiTv);
            collectorBar.addView(slot);
        }
    }

    private void updateUI() {
        runOnUiThread(() -> {
            // Coins
            coinsText.setText(NumberFormat.getNumberInstance(Locale.US).format(engine.getCoins()));

            // Level title
            if (engine.isDailyChallenge()) {
                levelTitle.setText("Daily Challenge");
                difficultyBadge.setText("HARD");
                difficultyBadge.setBackgroundResource(R.drawable.bg_difficulty_badge);
                difficultyBadge.getBackground().setTint(Color.parseColor("#EF4444")); // Red for hard
                difficultyBadge.setTextColor(Color.parseColor("#EF4444"));
            } else {
                levelTitle.setText("Level " + engine.getLevel());
                difficultyBadge.setText(engine.getDifficulty().toUpperCase());
                int color = Color.parseColor("#60A5FA"); // Blue for medium
                if ("Easy".equalsIgnoreCase(engine.getDifficulty())) {
                    color = Color.parseColor("#34D399"); // Emerald for easy
                } else if ("Hard".equalsIgnoreCase(engine.getDifficulty())) {
                    color = Color.parseColor("#EF4444"); // Red for hard
                }
                difficultyBadge.setBackgroundResource(R.drawable.bg_difficulty_badge);
                difficultyBadge.getBackground().setTint(color);
                difficultyBadge.setTextColor(color);
            }

            // Streak Info
            if (engine.getStreak() > 0) {
                streakContainer.setVisibility(View.VISIBLE);
                streakText.setText(String.valueOf(engine.getStreak()));
            } else {
                streakContainer.setVisibility(View.GONE);
            }

            // Combos Badge
            if (engine.getCombos() > 1) {
                comboBadge.setVisibility(View.VISIBLE);
                comboBadge.setText(engine.getCombos() + "x Combo 🔥");
            } else {
                comboBadge.setVisibility(View.GONE);
            }

            // Collector bar items
            List<Tile> collector = engine.getCollector();
            for (int i = 0; i < 7; i++) {
                FrameLayout slot = (FrameLayout) collectorBar.getChildAt(i);
                TextView emojiTv = (TextView) slot.getChildAt(0);
                if (i < collector.size()) {
                    Tile tile = collector.get(i);
                    emojiTv.setText(tile.getType());
                    emojiTv.setVisibility(View.VISIBLE);
                    slot.setBackgroundResource(R.drawable.bg_button_primary); // White/Gray body style
                } else {
                    emojiTv.setText("");
                    emojiTv.setVisibility(View.GONE);
                    slot.setBackgroundResource(R.drawable.bg_collector_slot); // Empty dashed slot
                }
            }

            // Progress Bar calculation
            // Base percentage on matched tiles vs total level tiles
            List<Tile> tiles = engine.getTiles();
            if (tiles != null && !tiles.isEmpty()) {
                int matchedCount = 0;
                for (Tile t : tiles) {
                    if (t.getStatus() == Tile.Status.MATCHED) {
                        matchedCount++;
                    }
                }
                float percentage = (float) matchedCount / tiles.size();
                ViewGroup.LayoutParams lp = progressBar.getLayoutParams();
                DisplayMetrics metrics = getResources().getDisplayMetrics();
                // progressBar track is match_parent, so we set width dynamically relative to parent layout width
                int totalWidth = metrics.widthPixels - (int) (32 * metrics.density); // subtract padding
                lp.width = (int) (totalWidth * percentage);
                progressBar.setLayoutParams(lp);
            }

            // Async Background Image Load
            loadBackgroundImage(engine.getLevel());
        });
    }

    private void loadBackgroundImage(int level) {
        int index = (level - 1) % BACKGROUNDS.length;
        final String url = BACKGROUNDS[index];
        new Thread(() -> {
            try {
                java.io.InputStream in = new java.net.URL(url).openStream();
                android.graphics.Bitmap bmp = android.graphics.BitmapFactory.decodeStream(in);
                runOnUiThread(() -> {
                    if (backgroundImage != null) {
                        backgroundImage.setImageBitmap(bmp);
                    }
                });
            } catch (Exception e) {
                // Ignore failure, falls back to slate_950 background of root FrameLayout
            }
        }).start();
    }

    private void handleHintClick() {
        if (hintClearRunnable != null) {
            mainHandler.removeCallbacks(hintClearRunnable);
        }

        List<String> hintIds = engine.handleHint();
        if (hintIds != null && !hintIds.isEmpty()) {
            gameView.setHints(hintIds);
            
            hintClearRunnable = () -> {
                gameView.setHints(null);
            };
            mainHandler.postDelayed(hintClearRunnable, 3000);
        }
        updateUI();
    }

    // ==========================================
    // GAME ENGINE LISTENER IMPLEMENTATION
    // ==========================================

    @Override
    public void onStateChanged(GameEngine.GameState newState) {
        runOnUiThread(() -> {
            if (newState == GameEngine.GameState.WON) {
                showWinDialog();
            } else if (newState == GameEngine.GameState.LOST) {
                showLoseDialog();
            }
        });
    }

    @Override
    public void onCoinsChanged(int newCoins, int spentDiff) {
        runOnUiThread(() -> coinsText.setText(NumberFormat.getNumberInstance(Locale.US).format(newCoins)));
    }

    @Override
    public void onCollectorUpdated() {
        updateUI();
        runOnUiThread(() -> gameView.invalidate());
    }

    @Override
    public void onPlaySound(String soundKey) {
        soundManager.play(soundKey);
    }

    @Override
    public void onTriggerHaptic(String strength) {
        hapticManager.trigger(strength);
    }

    @Override
    public void onSpeech(String text) {
        soundManager.speak(text);
    }

    @Override
    public void onReviveRequired() {
        runOnUiThread(this::showReviveDialog);
    }

    // ==========================================
    // OVERLAYS AND DIALOGS
    // ==========================================

    private void showWinDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_win);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        dialog.setCancelable(false);

        TextView winTitle = dialog.findViewById(R.id.winTitle);
        TextView winReward = dialog.findViewById(R.id.winReward);
        Button btnNextLevel = dialog.findViewById(R.id.btnNextLevel);

        if (engine.isDailyChallenge()) {
            winTitle.setText("DAILY WIN!");
            winReward.setText("+1,000 🪙");
        } else {
            winTitle.setText("WINNER!");
            winReward.setText("+200 🪙");
        }

        // Celebrate!
        confettiView.fire();
        ConfettiView dialogConfetti = dialog.findViewById(R.id.dialogConfettiView);
        if (dialogConfetti != null) {
            dialogConfetti.post(() -> dialogConfetti.fire());
        }

        // Show Interstitial Ad for every level 3 (3, 6, 9, 12, etc.) or daily challenge
        if (engine.isDailyChallenge() || (engine.getLevel() % 3 == 0)) {
            showInterstitial();
        }

        btnNextLevel.setOnClickListener(v -> {
            int currentDaily = getDailySeed();
            if (engine.isDailyChallenge()) {
                engine.addCoins(1000);
                engine.claimDailyReward(currentDaily);
                // Return to main level
                engine.initLevel(engine.getLevel(), true, this);
            } else {
                engine.addCoins(200);
                engine.setLevel(engine.getLevel() + 1);
                engine.initLevel(engine.getLevel(), true, this);
            }
            dialog.dismiss();
            updateUI();
            gameView.invalidate();
        });

        dialog.show();
    }

    private void showLoseDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_lose);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        dialog.setCancelable(false);

        TextView loseTitle = dialog.findViewById(R.id.loseTitle);
        Button btnTryAgain = dialog.findViewById(R.id.btnTryAgain);
        Button btnQuitToMap = dialog.findViewById(R.id.btnQuitToMap);

        if (engine.isDailyChallenge()) {
            loseTitle.setText("CHALLENGE FAILED");
            btnQuitToMap.setVisibility(View.VISIBLE);
        } else {
            loseTitle.setText("OUT OF SLOTS");
            btnQuitToMap.setVisibility(View.GONE);
        }

        btnTryAgain.setOnClickListener(v -> {
            if (engine.isDailyChallenge()) {
                engine.initDailyChallenge(getDailySeed());
            } else {
                engine.initLevel(engine.getLevel(), true, this);
            }
            dialog.dismiss();
            updateUI();
            gameView.invalidate();
        });

        btnQuitToMap.setOnClickListener(v -> {
            engine.initLevel(engine.getLevel(), true, this);
            dialog.dismiss();
            updateUI();
            gameView.invalidate();
        });

        dialog.show();
    }

    private void showReviveDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_revive);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.setCancelable(false);

        Button btnFreeRevive = dialog.findViewById(R.id.btnFreeRevive);
        Button btnPayRevive = dialog.findViewById(R.id.btnPayRevive);
        Button btnEndGame = dialog.findViewById(R.id.btnEndGame);

        // Simple AD Simulation for Free Revive
        btnFreeRevive.setOnClickListener(v -> {
            showRewardedAd(() -> {
                engine.executeRevive();
                confettiView.fireSmall(gameView.getWidth() / 2f, gameView.getHeight() / 2f);
                dialog.dismiss();
                updateUI();
                gameView.invalidate();
            });
        });

        btnPayRevive.setOnClickListener(v -> {
            if (engine.spendCoins(GameEngine.COST_REVIVE)) {
                engine.executeRevive();
                confettiView.fireSmall(gameView.getWidth() / 2f, gameView.getHeight() / 2f);
                dialog.dismiss();
                updateUI();
                gameView.invalidate();
            }
        });

        btnEndGame.setOnClickListener(v -> {
            engine.handleGiveUp();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void showSettingsDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_settings);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        Switch switchSound = dialog.findViewById(R.id.switchSound);
        Switch switchMusic = dialog.findViewById(R.id.switchMusic);
        Switch switchHaptics = dialog.findViewById(R.id.switchHaptics);
        Button btnFreeCoins = dialog.findViewById(R.id.btnFreeCoins);
        Button btnClose = dialog.findViewById(R.id.btnClose);

        // Set current values
        switchSound.setChecked(settingsSound);
        switchMusic.setChecked(settingsMusic);
        switchHaptics.setChecked(settingsHaptics);

        switchSound.setOnCheckedChangeListener((buttonView, isChecked) -> {
            settingsSound = isChecked;
            soundManager.setSoundEnabled(isChecked);
            saveSettings();
        });

        switchMusic.setOnCheckedChangeListener((buttonView, isChecked) -> {
            settingsMusic = isChecked;
            soundManager.setMusicEnabled(isChecked, this);
            saveSettings();
        });

        switchHaptics.setOnCheckedChangeListener((buttonView, isChecked) -> {
            settingsHaptics = isChecked;
            hapticManager.setHapticsEnabled(isChecked);
            saveSettings();
        });

        btnFreeCoins.setOnClickListener(v -> {
            showRewardedAd(() -> {
                engine.addCoins(50);
                soundManager.play("buy");
                updateUI();
            });
        });

        btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showHelpDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_help);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        Button btnGotIt = dialog.findViewById(R.id.btnGotIt);
        btnGotIt.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showSagaMap() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.layout_saga_map);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#0F172A")));
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);

        ImageButton btnMapBack = dialog.findViewById(R.id.btnMapBack);
        Button btnEasy = dialog.findViewById(R.id.btnEasy);
        Button btnMedium = dialog.findViewById(R.id.btnMedium);
        Button btnHard = dialog.findViewById(R.id.btnHard);
        ScrollView sagaMapScroll = dialog.findViewById(R.id.sagaMapScroll);
        SagaMapView sagaMapView = dialog.findViewById(R.id.sagaMapView);

        sagaMapView.setLevelsData(engine.getLevel());
        sagaMapView.setOnLevelSelectedListener(level -> {
            engine.initLevel(level, true, this);
            dialog.dismiss();
            updateUI();
            gameView.invalidate();
        });

        btnMapBack.setOnClickListener(v -> dialog.dismiss());

        // Configure difficulty buttons background & visual highlight
        View.OnClickListener diffClick = v -> {
            String diff = "Medium";
            if (v.getId() == R.id.btnEasy) diff = "Easy";
            else if (v.getId() == R.id.btnHard) diff = "Hard";

            engine.setDifficulty(diff);
            
            // Highlight active difficulty visually
            btnEasy.setBackgroundResource(diff.equalsIgnoreCase("Easy") ? R.drawable.bg_button_blue : android.R.color.transparent);
            btnMedium.setBackgroundResource(diff.equalsIgnoreCase("Medium") ? R.drawable.bg_button_blue : android.R.color.transparent);
            btnHard.setBackgroundResource(diff.equalsIgnoreCase("Hard") ? R.drawable.bg_button_blue : android.R.color.transparent);
        };

        btnEasy.setOnClickListener(diffClick);
        btnMedium.setOnClickListener(diffClick);
        btnHard.setOnClickListener(diffClick);

        // Pre-highlight current difficulty
        String currentDiff = engine.getDifficulty();
        btnEasy.setBackgroundResource(currentDiff.equalsIgnoreCase("Easy") ? R.drawable.bg_button_blue : android.R.color.transparent);
        btnMedium.setBackgroundResource(currentDiff.equalsIgnoreCase("Medium") ? R.drawable.bg_button_blue : android.R.color.transparent);
        btnHard.setBackgroundResource(currentDiff.equalsIgnoreCase("Hard") ? R.drawable.bg_button_blue : android.R.color.transparent);

        dialog.show();

        // Scroll to the current level node in saga map scroll after layout
        sagaMapScroll.post(() -> {
            int scrollY = sagaMapView.getScrollYForLevel(engine.getLevel());
            sagaMapScroll.scrollTo(0, Math.max(0, scrollY));
        });
    }

    private void saveSettings() {
        SharedPreferences.Editor editor = getSharedPreferences("zen-tile-prefs", MODE_PRIVATE).edit();
        editor.putBoolean("settings_sound", settingsSound);
        editor.putBoolean("settings_music", settingsMusic);
        editor.putBoolean("settings_haptics", settingsHaptics);
        editor.apply();
    }

    private int getDailySeed() {
        Calendar today = Calendar.getInstance();
        int year = today.get(Calendar.YEAR);
        int month = today.get(Calendar.MONTH) + 1;
        int day = today.get(Calendar.DAY_OF_MONTH);
        return year * 10000 + month * 100 + day;
    }

    @Override
    protected void onPause() {
        if (adView != null) {
            adView.pause();
        }
        super.onPause();
        if (engine != null) {
            engine.saveGameStateToPrefs(this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adView != null) {
            adView.resume();
        }
        applyImmersiveMode();
    }

    @Override
    protected void onDestroy() {
        if (adView != null) {
            adView.destroy();
        }
        if (soundManager != null) {
            soundManager.release();
        }
        super.onDestroy();
    }

    // ==========================================
    // ADMOB HELPERS
    // ==========================================

    private void initAdMob() {
        MobileAds.initialize(this, initializationStatus -> {
            runOnUiThread(this::loadBanner);
            runOnUiThread(this::loadInterstitial);
            runOnUiThread(this::loadRewardedAd);
        });
    }

    private void loadBanner() {
        FrameLayout bannerContainer = findViewById(R.id.bannerContainer);
        if (bannerContainer == null) return;

        adView = new AdView(this);
        adView.setAdUnitId("ca-app-pub-8347952847217732/4265596953");
        adView.setAdSize(AdSize.BANNER);

        bannerContainer.removeAllViews();
        bannerContainer.addView(adView);

        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);
    }

    private void loadInterstitial() {
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(this, "ca-app-pub-8347952847217732/6532667641", adRequest,
            new InterstitialAdLoadCallback() {
                @Override
                public void onAdLoaded(InterstitialAd interstitialAd) {
                    mInterstitialAd = interstitialAd;
                    mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                        @Override
                        public void onAdDismissedFullScreenContent() {
                            mInterstitialAd = null;
                            loadInterstitial(); // Preload next
                        }

                        @Override
                        public void onAdFailedToShowFullScreenContent(com.google.android.gms.ads.AdError adError) {
                            mInterstitialAd = null;
                            loadInterstitial();
                        }
                    });
                }

                @Override
                public void onAdFailedToLoad(LoadAdError loadAdError) {
                    mInterstitialAd = null;
                }
            });
    }

    private void showInterstitial() {
        if (mInterstitialAd != null) {
            mInterstitialAd.show(this);
        } else {
            Log.d("MainActivity", "The interstitial ad wasn't ready yet.");
        }
    }

    private void loadRewardedAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        RewardedAd.load(this, "ca-app-pub-8347952847217732/9317778932", adRequest,
            new RewardedAdLoadCallback() {
                @Override
                public void onAdFailedToLoad(LoadAdError loadAdError) {
                    mRewardedAd = null;
                }

                @Override
                public void onAdLoaded(RewardedAd rewardedAd) {
                    mRewardedAd = rewardedAd;
                    mRewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                        @Override
                        public void onAdDismissedFullScreenContent() {
                            mRewardedAd = null;
                            loadRewardedAd(); // Preload next
                        }

                        @Override
                        public void onAdFailedToShowFullScreenContent(com.google.android.gms.ads.AdError adError) {
                            mRewardedAd = null;
                            loadRewardedAd();
                        }
                    });
                }
            });
    }

    private void showRewardedAd(Runnable rewardCallback) {
        if (mRewardedAd != null) {
            mRewardedAd.show(this, new OnUserEarnedRewardListener() {
                @Override
                public void onUserEarnedReward(RewardItem rewardItem) {
                    runOnUiThread(rewardCallback);
                }
            });
        } else {
            Log.d("MainActivity", "Rewarded ad wasn't loaded yet. Running callback anyway.");
            runOnUiThread(rewardCallback);
        }
    }
}
