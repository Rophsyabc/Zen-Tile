package com.samueldev.zentile;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DURATION_MS = 2800;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Apply immersive fullscreen immediately
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);

        setContentView(R.layout.activity_splash);

        ImageView splashImage   = findViewById(R.id.splashImage);
        TextView welcomeText    = findViewById(R.id.splashWelcomeText);
        TextView titleText      = findViewById(R.id.splashTitleText);
        TextView taglineText    = findViewById(R.id.splashTagline);

        // --- Animate image: fade-in + scale up ---
        ObjectAnimator imgFade  = ObjectAnimator.ofFloat(splashImage,   "alpha", 0f, 1f);
        ObjectAnimator imgScaleX = ObjectAnimator.ofFloat(splashImage,  "scaleX", 0.6f, 1f);
        ObjectAnimator imgScaleY = ObjectAnimator.ofFloat(splashImage,  "scaleY", 0.6f, 1f);
        AnimatorSet imgAnim = new AnimatorSet();
        imgAnim.playTogether(imgFade, imgScaleX, imgScaleY);
        imgAnim.setDuration(700);
        imgAnim.setInterpolator(new AccelerateDecelerateInterpolator());
        imgAnim.setStartDelay(100);

        // --- Animate "Welcome to" text: fade-in + slide up ---
        ObjectAnimator wFade  = ObjectAnimator.ofFloat(welcomeText, "alpha", 0f, 1f);
        ObjectAnimator wTransY = ObjectAnimator.ofFloat(welcomeText, "translationY", 40f, 0f);
        AnimatorSet wAnim = new AnimatorSet();
        wAnim.playTogether(wFade, wTransY);
        wAnim.setDuration(500);
        wAnim.setInterpolator(new AccelerateDecelerateInterpolator());
        wAnim.setStartDelay(600);

        // --- Animate "Zen Tile" title ---
        ObjectAnimator tFade  = ObjectAnimator.ofFloat(titleText, "alpha", 0f, 1f);
        ObjectAnimator tTransY = ObjectAnimator.ofFloat(titleText, "translationY", 40f, 0f);
        AnimatorSet tAnim = new AnimatorSet();
        tAnim.playTogether(tFade, tTransY);
        tAnim.setDuration(500);
        tAnim.setInterpolator(new AccelerateDecelerateInterpolator());
        tAnim.setStartDelay(800);

        // --- Animate tagline ---
        ObjectAnimator tagFade = ObjectAnimator.ofFloat(taglineText, "alpha", 0f, 1f);
        tagFade.setDuration(500);
        tagFade.setStartDelay(1100);

        // Play all together
        imgAnim.start();
        wAnim.start();
        tAnim.start();
        tagFade.start();

        // After SPLASH_DURATION_MS, launch MainActivity
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, SPLASH_DURATION_MS);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }
}
