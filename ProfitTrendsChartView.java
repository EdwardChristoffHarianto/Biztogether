package com.example.biztogether;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import java.util.Arrays;

public class ProfitTrendsChartView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private double[] revenue = new double[0];
    private double[] expenses = new double[0];
    private String[] labels = new String[0];

    public ProfitTrendsChartView(Context context) {
        super(context);
    }

    public ProfitTrendsChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public ProfitTrendsChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setData(double[] revenue, double[] expenses, String[] labels) {
        this.revenue = revenue == null ? new double[0] : Arrays.copyOf(revenue, revenue.length);
        this.expenses = expenses == null ? new double[0] : Arrays.copyOf(expenses, expenses.length);
        this.labels = labels == null ? new String[0] : Arrays.copyOf(labels, labels.length);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float density = getResources().getDisplayMetrics().density;
        float left = 12 * density;
        float right = getWidth() - 12 * density;
        float top = 12 * density;
        float bottom = getHeight() - 25 * density;
        if (right <= left || bottom <= top) {
            return;
        }
        paint.setColor(0xFFE9EAF0);
        paint.setStrokeWidth(1 * density);
        for (int row = 0; row < 4; row++) {
            float y = top + (bottom - top) * row / 3f;
            canvas.drawLine(left, y, right, y, paint);
        }
        int count = Math.min(revenue.length, expenses.length);
        if (count == 0) {
            return;
        }
        double max = 1;
        for (int i = 0; i < count; i++) {
            max = Math.max(max, Math.max(revenue[i], expenses[i]));
        }
        float step = count == 1 ? 0 : (right - left) / (count - 1);
        Path revenuePath = new Path();
        Path expensesPath = new Path();
        for (int i = 0; i < count; i++) {
            float x = count == 1 ? (left + right) / 2f : left + step * i;
            float revenueY = bottom - (float) (Math.max(0, revenue[i]) / max) * (bottom - top) * 0.9f;
            float expenseY = bottom - (float) (Math.max(0, expenses[i]) / max) * (bottom - top) * 0.9f;
            if (i == 0) {
                revenuePath.moveTo(x, revenueY);
                expensesPath.moveTo(x, expenseY);
            } else {
                revenuePath.lineTo(x, revenueY);
                expensesPath.lineTo(x, expenseY);
            }
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.5f * density);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(0xFF6C3BAA);
        canvas.drawPath(revenuePath, paint);
        paint.setColor(0xFFEF4444);
        canvas.drawPath(expensesPath, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF6B7280);
        paint.setTextSize(10 * density);
        paint.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < count && i < labels.length; i++) {
            float x = count == 1 ? (left + right) / 2f : left + step * i;
            canvas.drawText(labels[i], x, getHeight() - 5 * density, paint);
        }
    }
}
