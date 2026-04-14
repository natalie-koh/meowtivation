package com.example.meowtivation;

import android.animation.ObjectAnimator;
import android.view.MotionEvent;
import android.view.View;

public class SwipeToDelete implements View.OnTouchListener {

    private final View targetView;
    private final Runnable onDelete;
    private float startX = 0f;
    private static final int SWIPE_THRESHOLD = 200;

    public SwipeToDelete(View targetView, Runnable onDelete) {
        this.targetView = targetView;
        this.onDelete = onDelete;
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        switch (event.getAction()) {

            case MotionEvent.ACTION_DOWN:
                startX = event.getRawX();
                return true;

            case MotionEvent.ACTION_MOVE:
                float deltaX = event.getRawX() - startX;
                if (deltaX < 0) { // only left swipe
                    targetView.setTranslationX(deltaX);
                }
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                float swipeDistance = event.getRawX() - startX;

                if (swipeDistance < -SWIPE_THRESHOLD) {
                    // Swipe far enough — animate out then delete
                    ObjectAnimator anim = ObjectAnimator.ofFloat(
                            targetView, "translationX", -targetView.getWidth()
                    );
                    anim.setDuration(200);
                    anim.addListener(new android.animation.AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(android.animation.Animator animation) {
                            onDelete.run();
                        }
                    });
                    anim.start();
                } else {
                    // Not far enough — snap back
                    ObjectAnimator.ofFloat(targetView, "translationX", 0f)
                            .setDuration(150)
                            .start();
                }
                return true;
        }
        return false;
    }
}
