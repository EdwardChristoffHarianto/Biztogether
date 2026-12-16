package com.example.biztogether;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import java.util.ArrayList;
import java.util.List;

public class StackedEquityBarView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final int[] colors = {
            0xff6c3baa, 0xff8b5cf6, 0xffa78bfa, 0xffc4b5fd, 0xffd8c8ed
    };
    private final List<Double> shares = new ArrayList<>();
    private float fillProgress;

    public StackedEquityBarView(Context context) {
        super(context);
    }

    public StackedEquityBarView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setShares(List<Double> amounts) {
        shares.clear();
        double total = 0;
        for (double amount : amounts) {
            total += Math.max(amount, 0);
        }
        if (total > 0) {
            for (double amount : amounts) {
                shares.add(Math.max(amount, 0) / total);
            }
        }
        ValueAnimator animator = ValueAnimator.ofFloat(0, 1);
        animator.setDuration(450);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(value -> {
            fillProgress = (Float) value.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (shares.isEmpty() || getWidth() == 0) {
            return;
        }
        float left = 0;
        for (int i = 0; i < shares.size(); i++) {
            float width = (float) (getWidth() * shares.get(i) * fillProgress);
            if (width <= 0) {
                continue;
            }
            rect.set(left, 0, left + width, getHeight());
            paint.setColor(colors[i % colors.length]);
            canvas.drawRect(rect, paint);
            left += width;
        }
    }
}
