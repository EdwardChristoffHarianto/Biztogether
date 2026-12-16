package com.example.biztogether;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;

import java.text.DecimalFormat;

public class AnimationUtils {
    private AnimationUtils() {
    }

    public static void applyPressScale(View view) {
        view.setOnTouchListener((target, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                target.animate().scaleX(0.97f).scaleY(0.97f).setDuration(120).start();
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                target.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
            }
            return false;
        });
    }

    public static void animateCountUp(TextView textView, double targetValue, boolean showCents) {
        DecimalFormat format = new DecimalFormat(showCents ? "'RM' #,##0.00" : "'RM' #,##0.##");
        textView.setFontFeatureSettings("tnum");
        ValueAnimator animator = ValueAnimator.ofFloat(0, (float) targetValue);
        animator.setDuration(450);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(value -> textView.setText(format.format((Float) value.getAnimatedValue())));
        animator.start();
    }

    public static void animateProportionalWidth(View view, float proportion) {
        float target = Math.max(0, Math.min(1, proportion));
        view.setPivotX(0);
        view.setScaleX(0);
        ValueAnimator animator = ValueAnimator.ofFloat(0, target);
        animator.setDuration(450);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(value -> view.setScaleX((Float) value.getAnimatedValue()));
        animator.start();
    }

    public static void applyListEntrance(ViewGroup viewGroup) {
        android.view.animation.LayoutAnimationController controller =
                android.view.animation.AnimationUtils.loadLayoutAnimation(viewGroup.getContext(), R.anim.layout_anim_fall_down);
        viewGroup.setLayoutAnimation(controller);
    }

    public static void startDrillDown(Activity activity, Intent intent) {
        activity.startActivity(intent);
        activity.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    public static void finishDrillDown(Activity activity) {
        activity.finish();
        activity.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    public static void startSplashTransition(Activity activity, Intent intent) {
        activity.startActivity(intent);
        activity.overridePendingTransition(R.anim.fade_in_fast, R.anim.fade_out_fast);
    }
}
