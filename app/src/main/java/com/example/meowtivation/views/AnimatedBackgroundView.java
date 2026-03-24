package com.example.meowtivation.views;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;
import com.example.meowtivation.R;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AnimatedBackgroundView extends View {

    private List<FloatingElement> clouds = new ArrayList<>();
    private List<FloatingElement> bubbles = new ArrayList<>();
    private Paint paint, gradientPaint;
    private Random random = new Random();
    private android.os.Handler handler = new android.os.Handler();
    private LinearGradient gradient;

    // ✅ Bitmaps for your drawn images
    private Bitmap cloudBitmap;
    private Bitmap[] bubbleBitmaps;

    public AnimatedBackgroundView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gradientPaint = new Paint();

        // ✅ Load your drawable images
        // Change "cloud" and "bubble" to match your exact drawable file names
        cloudBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.cloud);

        bubbleBitmaps = new Bitmap[]{
                BitmapFactory.decodeResource(context.getResources(), R.drawable.bubble1),
                BitmapFactory.decodeResource(context.getResources(), R.drawable.bubble2),
                BitmapFactory.decodeResource(context.getResources(), R.drawable.bubble3),
                BitmapFactory.decodeResource(context.getResources(), R.drawable.bubble4)
        };

        startAnimation();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);

        gradient = new LinearGradient(
                0, 0, 0, h,
                new int[]{
                        Color.parseColor("#7DD4F0"),
                        Color.parseColor("#A8E4F5"),
                        Color.parseColor("#D6F2FC"),
                        Color.parseColor("#FFFFFF")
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


        for (int i = 0; i < 10; i++) {
            clouds.add(new FloatingElement(
                    random.nextFloat() * w,
                    random.nextFloat() * h,
                    200 + random.nextInt(320), // cloud width 80-120dp
                    0.4f + random.nextFloat() * 0.4f,
                    i
            ));
        }

        // ✅ 4 bubbles
        for (int i = 0; i < 4; i++) {
            bubbles.add(new FloatingElement(random.nextFloat() * w,
                    random.nextFloat() * h,
                    80 + random.nextInt(180),
                    0.3f + random.nextFloat() * 0.4f,
                    i));
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Draw gradient background
        canvas.drawRect(0, 0, getWidth(), getHeight(), gradientPaint);

        // Draw clouds
        for (FloatingElement cloud : clouds) {
            if (cloudBitmap != null) {
                Bitmap scaled = Bitmap.createScaledBitmap(
                        cloudBitmap,
                        (int) cloud.size,
                        (int)(cloud.size * cloudBitmap.getHeight() / cloudBitmap.getWidth()),
                        true
                );
                paint.setAlpha(220);
                canvas.drawBitmap(scaled, cloud.x, cloud.y, paint);
            }
        }

        // ✅ Draw each bubble with its own image
        for (FloatingElement bubble : bubbles) {
            Bitmap bubbleBitmap = bubbleBitmaps[bubble.imageIndex];
            if (bubbleBitmap != null) {
                Bitmap scaled = Bitmap.createScaledBitmap(
                        bubbleBitmap,
                        (int) bubble.size,
                        (int) bubble.size,
                        true
                );
                paint.setAlpha(180);
                canvas.drawBitmap(scaled, bubble.x, bubble.y, paint);
            }
        }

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

        // Clouds drift left
        for (FloatingElement cloud : clouds) {
            cloud.x -= cloud.speed;
            if (cloud.x + cloud.size < 0) {
                cloud.x = w + cloud.size;
                cloud.y = random.nextFloat() * h;
            }
        }

        // Bubbles float up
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
        int imageIndex;

        FloatingElement(float x, float y, float size, float speed, int imageIndex) {
            this.x = x;
            this.y = y;
            this.size = size;
            this.speed = speed;
            this.imageIndex = imageIndex;
        }
    }
}
