package com.samueldev.zentile;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import androidx.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GameView extends View {

    private GameEngine engine;
    private float boardScale = 1.0f;
    private float layoutCenterX = 0f;
    private float layoutCenterY = 0f;
    private final Set<String> hintTileIds = new HashSet<>();

    private static final float BASE_TILE_WIDTH = 44f;
    private static final float BASE_TILE_HEIGHT = 52f;
    private static final float DRAW_TILE_WIDTH = 50f;
    private static final float DRAW_TILE_HEIGHT = 60f;

    // Paints
    private Paint cardPaint;
    private Paint borderPaint;
    private Paint shadowPaint;
    private Paint bevelPaint;
    private Paint emojiPaint;
    private Paint dimPaint;
    private Paint glowPaint;

    private float density;

    public interface TileClickListener {
        void onTileClicked(Tile tile);
    }

    private TileClickListener clickListener;

    public GameView(Context context) {
        super(context);
        init();
    }

    public GameView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public GameView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        density = getResources().getDisplayMetrics().density;
        
        cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setColor(Color.parseColor("#94a3b8"));
        
        shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        shadowPaint.setColor(Color.parseColor("#66000000"));
        
        bevelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bevelPaint.setColor(Color.parseColor("#cbd5e1"));
        
        emojiPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        emojiPaint.setTextAlign(Paint.Align.CENTER);
        emojiPaint.setColor(Color.BLACK);
        
        dimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dimPaint.setColor(Color.parseColor("#77000000")); // Dark translucent overlay for locked tiles
        
        glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setColor(Color.parseColor("#facc15")); // Yellow hint glow
    }

    public void setEngine(GameEngine engine) {
        this.engine = engine;
        updateBoardScale();
        invalidate();
    }

    public void setTileClickListener(TileClickListener listener) {
        this.clickListener = listener;
    }

    public void setHints(List<String> ids) {
        hintTileIds.clear();
        if (ids != null) {
            hintTileIds.addAll(ids);
        }
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        updateBoardScale();
    }

    private void updateBoardScale() {
        if (engine == null || getWidth() == 0 || getHeight() == 0) return;
        List<Tile> tiles = engine.getTiles();
        if (tiles == null || tiles.isEmpty()) return;

        float minX = 0f;
        float maxX = 0f;
        float minY = 0f;
        float maxY = 0f;
        boolean first = true;
        for (Tile tile : tiles) {
            // Keep the bounds fixed based on all level tiles to prevent shifting as matches are cleared
            if (first) {
                minX = tile.getX();
                maxX = tile.getX();
                minY = tile.getY();
                maxY = tile.getY();
                first = false;
            } else {
                if (tile.getX() < minX) minX = tile.getX();
                if (tile.getX() > maxX) maxX = tile.getX();
                if (tile.getY() < minY) minY = tile.getY();
                if (tile.getY() > maxY) maxY = tile.getY();
            }
        }

        if (first) return;

        float layoutWidth = (maxX - minX) * BASE_TILE_WIDTH + DRAW_TILE_WIDTH;
        float layoutHeight = (maxY - minY) * BASE_TILE_HEIGHT + DRAW_TILE_HEIGHT;

        // Add 32dp of safety padding
        // Bypass dynamic scaling so tiles are exactly the same size on every level
        boardScale = 0.95f;

        layoutCenterX = (minX + maxX) / 2f;
        layoutCenterY = (minY + maxY) / 2f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (engine == null) return;

        updateBoardScale();

        List<Tile> tiles = engine.getTiles();
        if (tiles == null || tiles.isEmpty()) return;

        // Sort tiles by Z layer ascending to draw bottom layers first
        List<Tile> sortedTiles = new ArrayList<>(tiles);
        Collections.sort(sortedTiles, new Comparator<Tile>() {
            @Override
            public int compare(Tile a, Tile b) {
                return Integer.compare(a.getZ(), b.getZ());
            }
        });

        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;

        float tileW = DRAW_TILE_WIDTH * boardScale * density;
        float tileH = DRAW_TILE_HEIGHT * boardScale * density;
        
        float baseStepW = BASE_TILE_WIDTH * boardScale * density;
        float baseStepH = BASE_TILE_HEIGHT * boardScale * density;

        for (Tile tile : sortedTiles) {
            if (tile.getStatus() != Tile.Status.BOARD) continue;

            float xPos = centerX + ((tile.getX() - layoutCenterX) * baseStepW);
            float yPos = centerY + ((tile.getY() - layoutCenterY) * baseStepH);

            drawTile(canvas, tile, xPos, yPos, tileW, tileH);
        }
    }

    private void drawTile(Canvas canvas, Tile tile, float cx, float cy, float w, float h) {
        float halfW = w / 2;
        float halfH = h / 2;
        
        float left = cx - halfW;
        float top = cy - halfH;
        float right = cx + halfW;
        float bottom = cy + halfH;

        float cornerRadius = 10f * boardScale * density;
        float shadowOffset = 6f * boardScale * density;
        float bevelOffset = 3f * boardScale * density;

        RectF rect = new RectF(left, top, right, bottom);

        // 1. Draw Tile Drop Shadow
        RectF shadowRect = new RectF(left, top + shadowOffset, right, bottom + shadowOffset);
        shadowPaint.setColor(Color.parseColor("#55000000"));
        canvas.drawRoundRect(shadowRect, cornerRadius, cornerRadius, shadowPaint);

        // 2. Draw 3D Bottom Bevel
        RectF bevelRect = new RectF(left, top + bevelOffset, right, bottom + bevelOffset);
        bevelPaint.setColor(Color.parseColor("#94a3b8"));
        canvas.drawRoundRect(bevelRect, cornerRadius, cornerRadius, bevelPaint);

        // 3. Draw Inner White Body
        RectF bodyRect = new RectF(left, top - bevelOffset, right, bottom - bevelOffset);
        
        // Gradient for premium sheen
        Shader shader = new LinearGradient(left, top - bevelOffset, right, bottom - bevelOffset,
                Color.WHITE, Color.parseColor("#f1f5f9"), Shader.TileMode.CLAMP);
        cardPaint.setShader(shader);
        canvas.drawRoundRect(bodyRect, cornerRadius, cornerRadius, cardPaint);
        cardPaint.setShader(null);

        // 4. Draw Tile Rim Border
        borderPaint.setStrokeWidth(1.5f * density);
        canvas.drawRoundRect(bodyRect, cornerRadius, cornerRadius, borderPaint);

        // 5. Draw Emoji Icon
        emojiPaint.setTextSize(21f * boardScale * density);
        
        // Centering text calculation
        Paint.FontMetrics fm = emojiPaint.getFontMetrics();
        float textY = bodyRect.centerY() - (fm.ascent + fm.descent) / 2 - (2f * density);
        canvas.drawText(tile.getType(), bodyRect.centerX(), textY, emojiPaint);

        // 6. Dim if Locked
        if (engine.isLocked(tile)) {
            canvas.drawRoundRect(bodyRect, cornerRadius, cornerRadius, dimPaint);
        }

        // 7. Glow if Highlighted Hint
        if (hintTileIds.contains(tile.getId())) {
            glowPaint.setStrokeWidth(4f * density);
            canvas.drawRoundRect(bodyRect, cornerRadius, cornerRadius, glowPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float tx = event.getX();
            float ty = event.getY();

            if (engine == null) return false;
            
            updateBoardScale();

            List<Tile> tiles = engine.getTiles();
            if (tiles == null || tiles.isEmpty()) return false;

            // Sort tiles by Z layer descending to evaluate top layer hits first
            List<Tile> sortedTiles = new ArrayList<>(tiles);
            Collections.sort(sortedTiles, new Comparator<Tile>() {
                @Override
                public int compare(Tile a, Tile b) {
                    return Integer.compare(b.getZ(), a.getZ()); // Descending
                }
            });

            int centerX = getWidth() / 2;
            int centerY = getHeight() / 2;

            float tileW = DRAW_TILE_WIDTH * boardScale * density;
            float tileH = DRAW_TILE_HEIGHT * boardScale * density;
            
            float baseStepW = BASE_TILE_WIDTH * boardScale * density;
            float baseStepH = BASE_TILE_HEIGHT * boardScale * density;

            for (Tile tile : sortedTiles) {
                if (tile.getStatus() != Tile.Status.BOARD) continue;

                float xPos = centerX + ((tile.getX() - layoutCenterX) * baseStepW);
                float yPos = centerY + ((tile.getY() - layoutCenterY) * baseStepH);

                float halfW = tileW / 2;
                float halfH = tileH / 2;

                if (tx >= xPos - halfW && tx <= xPos + halfW &&
                    ty >= yPos - halfH && ty <= yPos + halfH) {
                    
                    // Clicked this tile
                    if (!engine.isLocked(tile)) {
                        if (clickListener != null) {
                            clickListener.onTileClicked(tile);
                        }
                        invalidate();
                        return true;
                    }
                    // If locked, we don't click but consume the event so background taps don't trigger.
                    return true;
                }
            }
        }
        return super.onTouchEvent(event);
    }
}
