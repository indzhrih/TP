package ru.lab8.calculator;

import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

public final class SwipeListener implements View.OnTouchListener {
    private final GestureDetector detector;

    public SwipeListener(View view, Runnable left, Runnable right) {
        final float minDistance = 60 * view.getResources().getDisplayMetrics().density;
        detector = new GestureDetector(view.getContext(), new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onDown(MotionEvent e) { return true; }

            @Override public boolean onSingleTapUp(MotionEvent e) {
                view.performClick();
                return true;
            }

            @Override public boolean onFling(MotionEvent start, MotionEvent end, float vx, float vy) {
                if (start == null || end == null) return false;
                float dx = end.getX() - start.getX();
                float dy = end.getY() - start.getY();
                if (Math.abs(dx) < minDistance || Math.abs(dx) <= Math.abs(dy)) return false;
                Runnable action = dx < 0 ? left : right;
                if (action == null) return false;
                action.run();
                return true;
            }
        });
    }

    @Override public boolean onTouch(View v, MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            if (v.getParent() != null) v.getParent().requestDisallowInterceptTouchEvent(true);
        }
        detector.onTouchEvent(event);
        if (event.getActionMasked() == MotionEvent.ACTION_UP) {
            if (v.getParent() != null) v.getParent().requestDisallowInterceptTouchEvent(false);
        } else if (event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
            if (v.getParent() != null) v.getParent().requestDisallowInterceptTouchEvent(false);
        }
        return true;
    }
}
