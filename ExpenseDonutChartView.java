package com.example.biztogether;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.Arrays;
import java.util.Locale;

public class ExpenseDonutChartView extends View {
    private static final int[] COLORS = {
            0xFF6C3BAA, 0xFF3B82F6, 0xFFF59E0B, 0xFF10B981, 0xFF9CA3AF, 0xFFEF4444
    };
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String[] labels = new String[0];
    private double[] values = new double[0];
    private double total;

    public ExpenseDonutChartView(Context context) {
        super(context);
    }

    public ExpenseDonutChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public ExpenseDonutChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setSlices(String[] labels, double[] values, double total) {
        this.labels = labels == null ? new String[0] : Arrays.copyOf(labels, labels.length);
        this.values = values == null ? new double[0] : Arrays.copyOf(values, values.length);
        this.total = Math.max(0, total);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float density = getResources().getDisplayMetrics().density;
        float size = Math.min(getWidth(), getHeight()) - 24 * density;
        if (size <= 0) {
            return;
        }
        float left = (getWidth() - size) / 2f;
        float top = (getHeight() - size) / 2f;
        RectF bounds = new RectF(left, top, left + size, top + size);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(20 * density);
        paint.setStrokeCap(Paint.Cap.BUTT);
        paint.setColor(0xFFE9EAF0);
        canvas.drawArc(bounds, 0, 360, false, paint);

        double sum = 0;
        for (double value : values) {
            sum += Math.max(0, value);
        }
        float angle = -90;
        if (sum > 0) {
            for (int i = 0; i < values.length; i++) {
                float sweep = (float) (Math.max(0, values[i]) / sum * 360);
                paint.setColor(COLORS[i % COLORS.length]);
                canvas.drawArc(bounds, angle, sweep, false, paint);
                angle += sweep;
            }
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF111827);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(14 * density);
        canvas.drawText("Expenses", getWidth() / 2f, getHeight() / 2f - 3 * density, paint);
        paint.setColor(0xFF6B7280);
        paint.setTextSize(12 * density);
        canvas.drawText(String.format(Locale.getDefault(), "RM %,.0f", total),
                getWidth() / 2f, getHeight() / 2f + 16 * density, paint);
    }
}
