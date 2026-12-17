package com.example.biztogether;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import java.util.Arrays;

public class RevenueAreaChartView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private double[] values = new double[0];
    private String[] labels = new String[0];

    public RevenueAreaChartView(Context context) {
        super(context);
        init();
    }

    public RevenueAreaChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public RevenueAreaChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    public void setData(double[] values, String[] labels) {
        this.values = values == null ? new double[0] : Arrays.copyOf(values, values.length);
        this.labels = labels == null ? new String[0] : Arrays.copyOf(labels, labels.length);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float density = getResources().getDisplayMetrics().density;
        float left = 34 * density;
        float right = getWidth() - 10 * density;
        float top = 14 * density;
        float bottom = getHeight() - 25 * density;
        if (right <= left || bottom <= top) {
            return;
        }

        paint.setStrokeWidth(1 * density);
        paint.setColor(0xFFE9EAF0);
        for (int i = 0; i < 4; i++) {
            float y = top + (bottom - top) * i / 3f;
            canvas.drawLine(left, y, right, y, paint);
        }

        int count = values.length;
        if (count == 0) {
            return;
        }
        double max = 0;
        for (double value : values) {
            max = Math.max(max, value);
        }
        float step = count == 1 ? 0 : (right - left) / (count - 1);
        Path area = new Path();
        Path line = new Path();
        for (int i = 0; i < count; i++) {
            float x = count == 1 ? (left + right) / 2f : left + step * i;
            float y = bottom - (float) (Math.max(0, values[i]) / Math.max(1, max)) * (bottom - top) * 0.88f;
            if (i == 0) {
                area.moveTo(x, bottom);
                area.lineTo(x, y);
                line.moveTo(x, y);
            } else {
                area.lineTo(x, y);
                line.lineTo(x, y);
            }
            area.lineTo(x, y);
        }
        float lastX = count == 1 ? (left + right) / 2f : left + step * (count - 1);
        area.lineTo(lastX, bottom);
        area.close();
        paint.setColor(0x336C3BAA);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawPath(area, paint);
        paint.setColor(0xFF6C3BAA);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.5f * density);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(line, paint);
        paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < count; i++) {
            float x = count == 1 ? (left + right) / 2f : left + step * i;
            float y = bottom - (float) (Math.max(0, values[i]) / Math.max(1, max)) * (bottom - top) * 0.88f;
            canvas.drawCircle(x, y, 3 * density, paint);
        }
        paint.setColor(0xFF6B7280);
        paint.setTextSize(10 * density);
        paint.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < count && i < labels.length; i++) {
            float x = count == 1 ? (left + right) / 2f : left + step * i;
            canvas.drawText(labels[i], x, getHeight() - 5 * density, paint);
        }
    }
}
