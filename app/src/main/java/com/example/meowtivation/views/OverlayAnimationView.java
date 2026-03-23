package com.example.meowtivation.views;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class OverlayAnimationView extends View {

    private List<FloatingElement> clouds = new ArrayList<>();
    private List<FloatingElement> bubbles = new ArrayList<>();
    private Paint cloudPaint, bubblePaint;
    private Random random = new Random();
    private android.os.Handler handler = new android.os.Handler();

    public OverlayAnimationView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setBackgroundColor(Color.TRANSPARENT); // ✅ must be transparent
        init();
    }

    private void init() {
        cloudPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cloudPaint.setColor(Color.WHITE);

        bubblePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bubblePaint.setStyle(Paint.Style.STROKE);
        bubblePaint.setStrokeWidth(2f);

        startAnimation();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);

        // Fewer elements for overlay — just enough to pass over UI
        for (int i = 0; i < 4; i++) {
            clouds.add(new FloatingElement(
                    random.nextFloat() * w,
                    random.nextFloat() * h,
                    40 + random.nextInt(50),
                    0.5f + random.nextFloat() * 0.7f,
                    160
            ));
        }

        for (int i = 0; i < 5; i++) {
            bubbles.add(new FloatingElement(
                    random.nextFloat() * w,
                    random.nextFloat() * h,
                    6 + random.nextInt(12),
                    0.4f + random.nextFloat() * 0.5f,
                    120
            ));
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();

        for (FloatingElement cloud : clouds) {
            drawPixelCloud(canvas, cloud.x, cloud.y, cloud.size, cloud.alpha);
        }

        for (FloatingElement bubble : bubbles) {
            drawBubble(canvas, bubble.x, bubble.y, bubble.size, bubble.alpha);
        }
    }

    private void drawPixelCloud(Canvas canvas, float x, float y, float size, int alpha) {
        float px = size / 5f;
        cloudPaint.setAlpha(alpha);
        canvas.drawRect(x,          y + px,     x + size,           y + px * 3, cloudPaint);
        canvas.drawRect(x + px,     y,          x + size - px,      y + px * 2, cloudPaint);
        canvas.drawRect(x + px * 2, y - px,     x + size - px * 2,  y + px,     cloudPaint);
    }

    private void drawBubble(Canvas canvas, float x, float y, float size, int alpha) {
        bubblePaint.setColor(Color.parseColor("#B8DFF4"));
        bubblePaint.setAlpha(alpha);
        canvas.drawCircle(x, y, size, bubblePaint);
    }

    private void startAnimation() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                updateElements();
                invalidate();
                handler.postDelayed(this, 16);
            }
        }, 16);
    }

    private void updateElements() {
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;

        for (FloatingElement cloud : clouds) {
            cloud.x -= cloud.speed;
            if (cloud.x + cloud.size < 0) {
                cloud.x = w + cloud.size;
                cloud.y = random.nextFloat() * h;
            }
        }

        for (FloatingElement bubble : bubbles) {
            bubble.y -= bubble.speed;
            if (bubble.y + bubble.size < 0) {
                bubble.y = h + bubble.size;
                bubble.x = random.nextFloat() * w;
            }
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacksAndMessages(null);
    }

    private static class FloatingElement {
        float x, y, size, speed;
        int alpha;

        FloatingElement(float x, float y, float size, float speed, int alpha) {
            this.x = x;
            this.y = y;
            this.size = size;
            this.speed = speed;
            this.alpha = alpha;
        }
    }
}
