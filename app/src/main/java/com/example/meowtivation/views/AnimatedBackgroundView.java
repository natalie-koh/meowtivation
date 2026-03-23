package com.example.meowtivation.views;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AnimatedBackgroundView extends View {

    private List<FloatingElement> clouds = new ArrayList<>();
    private List<FloatingElement> bubbles = new ArrayList<>();
    private Paint cloudPaint, bubblePaint, gradientPaint;
    private Random random = new Random();
    private android.os.Handler handler = new android.os.Handler();
    private LinearGradient gradient;

    public AnimatedBackgroundView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        cloudPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cloudPaint.setColor(Color.WHITE);

        bubblePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bubblePaint.setStyle(Paint.Style.STROKE);
        bubblePaint.setStrokeWidth(2.5f);

        gradientPaint = new Paint();
        startAnimation();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);

        // ✅ Blue to white gradient matching your screenshot
        gradient = new LinearGradient(
                0, 0, 0, h,
                new int[]{
                        Color.parseColor("#7DD4F0"), // bright blue top
                        Color.parseColor("#A8E4F5"), // mid blue
                        Color.parseColor("#D6F2FC"), // light blue
                        Color.parseColor("#FFFFFF")  // white bottom
                },
                new float[]{0f, 0.35f, 0.7f, 1f},
                Shader.TileMode.CLAMP
        );
        gradientPaint.setShader(gradient);
        spawnInitialElements(w, h);
    }

    private void spawnInitialElements(int w, int h) {
        clouds.clear();
        bubbles.clear();

        // 7 clouds at varying heights
        for (int i = 0; i < 7; i++) {
            clouds.add(new FloatingElement(
                    random.nextFloat() * w,
                    random.nextFloat() * h,
                    50 + random.nextInt(70),
                    0.4f + random.nextFloat() * 0.6f,
                    200 + random.nextInt(55)  // white with slight transparency
            ));
        }

        // 10 bubbles
        for (int i = 0; i < 10; i++) {
            bubbles.add(new FloatingElement(
                    random.nextFloat() * w,
                    random.nextFloat() * h,
                    8 + random.nextInt(18),
                    0.3f + random.nextFloat() * 0.5f,
                    150 + random.nextInt(100)
            ));
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();

        // Draw gradient background
        canvas.drawRect(0, 0, w, h, gradientPaint);

        // Draw clouds BEHIND (drawn first = behind everything)
        for (FloatingElement cloud : clouds) {
            drawPixelCloud(canvas, cloud.x, cloud.y, cloud.size, cloud.alpha);
        }

        // Draw bubbles
        for (FloatingElement bubble : bubbles) {
            drawBubble(canvas, bubble.x, bubble.y, bubble.size, bubble.alpha);
        }
    }

    private void drawPixelCloud(Canvas canvas, float x, float y, float size, int alpha) {
        float px = size / 5f;
        cloudPaint.setAlpha(alpha);

        // Pixel cloud shape using rectangles
        canvas.drawRect(x,          y + px,     x + size,           y + px * 3, cloudPaint);
        canvas.drawRect(x + px,     y,          x + size - px,      y + px * 2, cloudPaint);
        canvas.drawRect(x + px * 2, y - px,     x + size - px * 2,  y + px,     cloudPaint);
    }

    private void drawBubble(Canvas canvas, float x, float y, float size, int alpha) {
        int[] bubbleColors = {
                Color.parseColor("#B8DFF4"),  // soft blue
                Color.parseColor("#FFFFFF"),  // white
                Color.parseColor("#CCF0FF"),  // pale cyan
        };
        bubblePaint.setColor(bubbleColors[random.nextInt(bubbleColors.length)]);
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

        // Clouds drift left slowly
        for (FloatingElement cloud : clouds) {
            cloud.x -= cloud.speed;
            if (cloud.x + cloud.size < 0) {
                cloud.x = w + cloud.size;
                cloud.y = random.nextFloat() * h;
            }
        }

        // Bubbles float upward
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
