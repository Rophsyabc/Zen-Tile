package com.samueldev.zentile;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Custom confetti particle animation view.
 * Replaces the canvas-confetti JS library with a native Android implementation.
 */
public class ConfettiView extends View {

    private static final int MAX_PARTICLES = 200;
    private static final long ANIMATION_DURATION_MS = 4000;

    private final List<Particle> particles = new ArrayList<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();
    private long startTime = 0;
    private boolean running = false;

    private static final int[] DEFAULT_COLORS = {
        Color.parseColor("#FF9933"), // Orange
        Color.parseColor("#FFFFFF"), // White
        Color.parseColor("#138808"), // Green
        Color.parseColor("#facc15"), // Yellow
        Color.parseColor("#3b82f6"), // Blue
        Color.parseColor("#ef4444"), // Red
        Color.parseColor("#a855f7"), // Purple
    };

    private static class Particle {
        float x, y;
        float vx, vy;
        float gravity;
        float rotation;
        float rotationSpeed;
        float size;
        int color;
        float alpha;
        int shape; // 0 = rect, 1 = circle
    }

    public ConfettiView(Context context) {
        super(context);
    }

    public ConfettiView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public ConfettiView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    /**
     * Fire a burst of confetti from the bottom corners of the view.
     */
    public void fire() {
        particles.clear();
        float density = getResources().getDisplayMetrics().density;
        int width = getWidth();
        int height = getHeight();
        if (width == 0 || height == 0) return;

        for (int i = 0; i < MAX_PARTICLES; i++) {
            Particle p = new Particle();

            // Alternate origin between left and right bottom corners
            if (i % 2 == 0) {
                p.x = width * 0.1f + random.nextFloat() * width * 0.15f;
            } else {
                p.x = width * 0.75f + random.nextFloat() * width * 0.15f;
            }
            p.y = height * 0.85f + random.nextFloat() * height * 0.1f;

            float angle;
            if (p.x < width / 2f) {
                angle = (float) Math.toRadians(45 + random.nextFloat() * 50);
            } else {
                angle = (float) Math.toRadians(90 + random.nextFloat() * 50);
            }

            float speed = (12f + random.nextFloat() * 20f) * density;
            p.vx = (float) Math.cos(angle) * speed * (p.x < width / 2f ? 1 : -1);
            p.vy = -(float) Math.sin(angle) * speed;
            p.gravity = (0.3f + random.nextFloat() * 0.5f) * density;
            p.rotation = random.nextFloat() * 360f;
            p.rotationSpeed = -180f + random.nextFloat() * 360f;
            p.size = (4f + random.nextFloat() * 8f) * density;
            p.color = DEFAULT_COLORS[random.nextInt(DEFAULT_COLORS.length)];
            p.alpha = 1.0f;
            p.shape = random.nextInt(2);

            particles.add(p);
        }

        startTime = System.currentTimeMillis();
        running = true;
        setVisibility(VISIBLE);
        invalidate();
    }

    /**
     * Fire a smaller burst centered at a specific point (for revive celebration).
     */
    public void fireSmall(float originX, float originY) {
        particles.clear();
        float density = getResources().getDisplayMetrics().density;
        int count = 80;

        for (int i = 0; i < count; i++) {
            Particle p = new Particle();
            p.x = originX;
            p.y = originY;

            float angle = (float) Math.toRadians(random.nextFloat() * 360.0);
            float speed = (6f + random.nextFloat() * 14f) * density;
            p.vx = (float) Math.cos(angle) * speed;
            p.vy = (float) Math.sin(angle) * speed;
            p.gravity = (0.2f + random.nextFloat() * 0.4f) * density;
            p.rotation = random.nextFloat() * 360f;
            p.rotationSpeed = -180f + random.nextFloat() * 360f;
            p.size = (3f + random.nextFloat() * 6f) * density;
            p.color = DEFAULT_COLORS[random.nextInt(DEFAULT_COLORS.length)];
            p.alpha = 1.0f;
            p.shape = random.nextInt(2);

            particles.add(p);
        }

        startTime = System.currentTimeMillis();
        running = true;
        setVisibility(VISIBLE);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!running || particles.isEmpty()) return;

        long elapsed = System.currentTimeMillis() - startTime;
        float progress = (float) elapsed / ANIMATION_DURATION_MS;

        if (progress >= 1.0f) {
            running = false;
            particles.clear();
            setVisibility(GONE);
            return;
        }

        float dt = 0.016f; // ~60fps frame time

        for (Particle p : particles) {
            // Physics update
            p.vy += p.gravity;
            p.x += p.vx * dt * 60f;
            p.y += p.vy * dt * 60f;
            p.rotation += p.rotationSpeed * dt;
            p.vx *= 0.99f; // Air resistance

            // Fade out in the last 40% of the animation
            if (progress > 0.6f) {
                p.alpha = Math.max(0, 1.0f - ((progress - 0.6f) / 0.4f));
            }

            // Draw particle
            paint.setColor(p.color);
            paint.setAlpha((int) (p.alpha * 255));

            canvas.save();
            canvas.translate(p.x, p.y);
            canvas.rotate(p.rotation);

            if (p.shape == 0) {
                // Rectangle confetti
                canvas.drawRect(-p.size / 2, -p.size / 4, p.size / 2, p.size / 4, paint);
            } else {
                // Circle confetti
                canvas.drawCircle(0, 0, p.size / 3, paint);
            }

            canvas.restore();
        }

        // Request next frame
        invalidate();
    }
}
