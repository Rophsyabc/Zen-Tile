package com.samueldev.zentile;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.util.Log;

public class HapticManager {
    private static final String TAG = "HapticManager";
    private static HapticManager instance;

    private boolean hapticsEnabled = false; // Off by default as in settings JSON: {haptics: false}
    private Vibrator vibrator;

    private HapticManager(Context context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibratorManager vibratorManager = (VibratorManager) context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                if (vibratorManager != null) {
                    vibrator = vibratorManager.getDefaultVibrator();
                }
            }
            if (vibrator == null) {
                vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize Vibrator", e);
        }
    }

    public static synchronized HapticManager getInstance(Context context) {
        if (instance == null) {
            instance = new HapticManager(context.getApplicationContext());
        }
        return instance;
    }

    public void setHapticsEnabled(boolean enabled) {
        this.hapticsEnabled = enabled;
    }

    public boolean isHapticsEnabled() {
        return hapticsEnabled;
    }

    public void trigger(String strength) {
        if (!hapticsEnabled || vibrator == null || !vibrator.hasVibrator()) return;

        int durationMs;
        int amplitude;

        switch (strength.toLowerCase()) {
            case "heavy":
                durationMs = 60;
                amplitude = VibrationEffect.DEFAULT_AMPLITUDE;
                break;
            case "medium":
                durationMs = 30;
                amplitude = VibrationEffect.DEFAULT_AMPLITUDE;
                break;
            case "light":
            default:
                durationMs = 10;
                amplitude = 120; // Slightly lower amplitude for light tick
                break;
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude));
            } else {
                vibrator.vibrate(durationMs);
            }
        } catch (Exception e) {
            Log.e(TAG, "Vibration failed", e);
        }
    }
}
