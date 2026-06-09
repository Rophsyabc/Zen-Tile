package com.samueldev.zentile;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import androidx.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class SagaMapView extends View {

    private static final int TOTAL_LEVELS = 1000;
    private float nodeSpacing;
    private float horizontalAmplitude;
    private float nodeRadius;
    private float density;

    private int currentLevel = 1;
    private int selectedLevel = -1;

    private Paint linePaint;
    private Paint nodeBgPaint;
    private Paint nodeBorderPaint;
    private Paint textPaint;
    private Paint badgeBgPaint;
    private Paint badgeTextPaint;

    public interface OnLevelSelectedListener {
        void onLevelSelected(int level);
    }

    private OnLevelSelectedListener listener;

    public SagaMapView(Context context) {
        super(context);
        init();
    }

    public SagaMapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SagaMapView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        density = getResources().getDisplayMetrics().density;
        nodeSpacing = 110f * density;
        horizontalAmplitude = 75f * density;
        nodeRadius = 26f * density;

        linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(4f * density);

        nodeBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        nodeBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        nodeBorderPaint.setStyle(Paint.Style.STROKE);
        nodeBorderPaint.setStrokeWidth(4f * density);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(16f * density);
        textPaint.setFakeBoldText(true);

        badgeBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        badgeBgPaint.setColor(Color.parseColor("#ef4444")); // Red background for current badge to stand out

        badgeTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        badgeTextPaint.setColor(Color.WHITE); // White text
        badgeTextPaint.setTextSize(10f * density);
        badgeTextPaint.setTextAlign(Paint.Align.CENTER);
        badgeTextPaint.setFakeBoldText(true);
    }

    public void setLevelsData(int currentLevel) {
        this.currentLevel = currentLevel;
        invalidate();
    }

    public void setOnLevelSelectedListener(OnLevelSelectedListener listener) {
        this.listener = listener;
    }

    public int getScrollYForLevel(int level) {
        float nodeY = getNodeY(level);
        return (int) (nodeY - getHeight() / 2f);
    }

    private float getNodeX(int level, float centerX) {
        // Horizontal offset based on sine wave
        return centerX + (float) Math.sin(level * 0.4) * horizontalAmplitude;
    }

    private float getNodeY(int level) {
        // Level 1 is at the top, Level 1000 is at the bottom
        // Add padding at top and bottom
        float topPadding = 120f * density;
        return (level - 1) * nodeSpacing + topPadding;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        if (width == 0) width = getResources().getDisplayMetrics().widthPixels;
        
        // Dynamic height: TOTAL_LEVELS * nodeSpacing + top/bottom padding
        float topPadding = 120f * density;
        float bottomPadding = 120f * density;
        int height = (int) (TOTAL_LEVELS * nodeSpacing + topPadding + bottomPadding);
        
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float centerX = getWidth() / 2f;

        // Draw connections first
        // Draw connection lines starting from level 1 up to level 1000
        for (int i = 1; i < TOTAL_LEVELS; i++) {
            float x1 = getNodeX(i, centerX);
            float y1 = getNodeY(i);
            float x2 = getNodeX(i + 1, centerX);
            float y2 = getNodeY(i + 1);

            boolean isAccessible = (i <= currentLevel + 1);

            if (isAccessible) {
                linePaint.setColor(Color.parseColor("#facc15")); // Yellow connection
                linePaint.setPathEffect(null);
            } else {
                linePaint.setColor(Color.parseColor("#33ffffff")); // Translucent white for locked
                linePaint.setPathEffect(new DashPathEffect(new float[]{10f * density, 8f * density}, 0));
            }

            canvas.drawLine(x1, y1, x2, y2, linePaint);
        }

        // Reset path effect
        linePaint.setPathEffect(null);

        // Draw nodes
        for (int i = 1; i <= TOTAL_LEVELS; i++) {
            float cx = getNodeX(i, centerX);
            float cy = getNodeY(i);

            boolean isCurrent = (i == currentLevel);
            boolean isUnlocked = (i <= currentLevel);
            boolean isNext = (i == currentLevel + 1);
            boolean isLocked = (i > currentLevel + 1);

            // Configure paint colors
            if (isCurrent) {
                nodeBgPaint.setColor(Color.parseColor("#facc15")); // Gold fill
                nodeBorderPaint.setColor(Color.WHITE);
                textPaint.setColor(Color.parseColor("#020617")); // Dark text
            } else if (isUnlocked) {
                nodeBgPaint.setColor(Color.WHITE);
                nodeBorderPaint.setColor(Color.parseColor("#60a5fa")); // Blue border
                textPaint.setColor(Color.parseColor("#2563eb")); // Blue text
            } else if (isNext) {
                nodeBgPaint.setColor(Color.parseColor("#2563eb")); // Blue fill
                nodeBorderPaint.setColor(Color.WHITE);
                textPaint.setColor(Color.WHITE);
            } else {
                nodeBgPaint.setColor(Color.parseColor("#334155")); // Dark slate fill
                nodeBorderPaint.setColor(Color.parseColor("#475569")); // Muted border
                textPaint.setColor(Color.parseColor("#94a3b8")); // Gray text
            }

            // Draw Node Circle
            canvas.drawCircle(cx, cy, nodeRadius, nodeBgPaint);
            canvas.drawCircle(cx, cy, nodeRadius, nodeBorderPaint);

            // Draw Level Number Text
            String levelText = String.valueOf(i);
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textY = cy - (fm.ascent + fm.descent) / 2f;
            canvas.drawText(levelText, cx, textY, textPaint);

            // If current level, draw a badge underneath it
            if (isCurrent) {
                float badgeW = 70f * density;
                float badgeH = 18f * density;
                RectF badgeRect = new RectF(
                        cx - badgeW / 2f,
                        cy + nodeRadius + 4f * density,
                        cx + badgeW / 2f,
                        cy + nodeRadius + 4f * density + badgeH
                );
                canvas.drawRoundRect(badgeRect, 6f * density, 6f * density, badgeBgPaint);
                
                Paint.FontMetrics bfm = badgeTextPaint.getFontMetrics();
                float btextY = badgeRect.centerY() - (bfm.ascent + bfm.descent) / 2f;
                canvas.drawText("CURRENT", cx, btextY, badgeTextPaint);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP) {
            float tx = event.getX();
            float ty = event.getY();

            float centerX = getWidth() / 2f;

            // Check if user tapped a node
            for (int i = 1; i <= TOTAL_LEVELS; i++) {
                float cx = getNodeX(i, centerX);
                float cy = getNodeY(i);

                float dx = tx - cx;
                float dy = ty - cy;
                float distSq = dx * dx + dy * dy;

                if (distSq <= nodeRadius * nodeRadius * 1.5f) { // slightly larger hit target
                    boolean accessible = (i <= currentLevel + 1);
                    if (accessible) {
                        selectedLevel = i;
                        if (listener != null) {
                            listener.onLevelSelected(i);
                        }
                        return true;
                    }
                    break;
                }
            }
        }
        return true; // Return true to consume touches
    }
}
