package com.weightloss.helper.ui.chart;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import com.weightloss.helper.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Bar chart for locally aggregated daily calorie intake.
 */
public final class CalorieBarChartView extends View {

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint targetPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF barRect = new RectF();
    private List<Double> values = Collections.emptyList();
    private List<String> labels = Collections.emptyList();
    private double recommendedCalories = 1800;

    public CalorieBarChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initPaints();
    }

    private void initPaints() {
        gridPaint.setColor(getContext().getColor(R.color.chart_grid));
        gridPaint.setStrokeWidth(dp(1));

        axisTextPaint.setColor(getContext().getColor(R.color.text_secondary));
        axisTextPaint.setTextSize(dp(10));
        axisTextPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));

        barPaint.setColor(getContext().getColor(R.color.chart_bar));
        barPaint.setStyle(Paint.Style.FILL);

        targetPaint.setColor(getContext().getColor(R.color.chart_target));
        targetPaint.setStrokeWidth(dp(1.4f));
        targetPaint.setStyle(Paint.Style.STROKE);
        targetPaint.setPathEffect(new DashPathEffect(
                new float[]{dp(6), dp(5)}, 0));

        emptyPaint.setColor(getContext().getColor(R.color.text_secondary));
        emptyPaint.setTextSize(dp(13));
        emptyPaint.setTextAlign(Paint.Align.CENTER);
        emptyPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
    }

    public void setData(
            List<Double> values,
            List<String> labels,
            double recommendedCalories) {
        this.values = new ArrayList<>(values);
        this.labels = new ArrayList<>(labels);
        this.recommendedCalories = recommendedCalories;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float left = dp(38);
        float right = getWidth() - dp(18);
        float top = dp(14);
        float bottom = getHeight() - dp(28);
        if (right <= left || bottom <= top) {
            return;
        }

        boolean hasData = false;
        double maxData = recommendedCalories;
        for (Double value : values) {
            if (value != null && value > 0) {
                hasData = true;
                maxData = Math.max(maxData, value);
            }
        }

        if (!hasData) {
            canvas.drawText(getResources().getString(R.string.chart_no_data),
                    (left + right) / 2f,
                    (top + bottom) / 2f,
                    emptyPaint);
            return;
        }

        int maxValue = ((int) Math.ceil(maxData / 500d)) * 500;
        for (int i = 0; i < 4; i++) {
            float ratio = i / 3f;
            float y = top + (bottom - top) * ratio;
            canvas.drawLine(left, y, right, y, gridPaint);

            int labelValue = Math.round(maxValue * (1f - ratio));
            axisTextPaint.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText(String.valueOf(labelValue),
                    left - dp(6), y + dp(3.5f), axisTextPaint);
        }

        int count = values.size();
        float slotWidth = (right - left) / Math.max(1, count);
        float barWidth = Math.min(dp(22), slotWidth * 0.62f);
        for (int i = 0; i < count; i++) {
            Double value = values.get(i);
            if (value == null || value <= 0) {
                continue;
            }
            float centerX = left + slotWidth * i + slotWidth / 2f;
            float barTop = bottom - (bottom - top) * (float) (value / maxValue);
            barRect.set(centerX - barWidth / 2f, barTop,
                    centerX + barWidth / 2f, bottom);
            canvas.drawRoundRect(barRect, dp(4), dp(4), barPaint);
        }

        float targetY = bottom
                - (bottom - top) * (float) (recommendedCalories / maxValue);
        canvas.drawLine(left, targetY, right, targetY, targetPaint);

        axisTextPaint.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < Math.min(labels.size(), count); i++) {
            String label = labels.get(i);
            if (label != null && !label.isEmpty()) {
                float x = left + slotWidth * i + slotWidth / 2f;
                canvas.drawText(label, x, getHeight() - dp(7), axisTextPaint);
            }
        }
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
