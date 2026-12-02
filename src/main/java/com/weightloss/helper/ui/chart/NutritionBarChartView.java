package com.weightloss.helper.ui.chart;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import com.weightloss.helper.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Categorical bar chart for aggregated macronutrient intake.
 */
public final class NutritionBarChartView extends View {

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valueTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tooltipBackgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tooltipTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint[] barPaints = {
            new Paint(Paint.ANTI_ALIAS_FLAG),
            new Paint(Paint.ANTI_ALIAS_FLAG),
            new Paint(Paint.ANTI_ALIAS_FLAG)
    };
    private final RectF barRect = new RectF();
    private final RectF tooltipRect = new RectF();
    private List<Double> values = Collections.emptyList();
    private List<String> labels = Collections.emptyList();
    private int selectedIndex = -1;
    private float touchDownX;
    private float touchDownY;
    private boolean touchMoved;
    private final int touchSlop;

    public NutritionBarChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        initPaints();
    }

    private void initPaints() {
        gridPaint.setColor(getContext().getColor(R.color.chart_grid));
        gridPaint.setStrokeWidth(dp(1));

        axisTextPaint.setColor(getContext().getColor(R.color.text_secondary));
        axisTextPaint.setTextSize(dp(10));
        axisTextPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));

        valueTextPaint.setColor(getContext().getColor(R.color.text_secondary));
        valueTextPaint.setTextSize(dp(10));
        valueTextPaint.setTextAlign(Paint.Align.CENTER);
        valueTextPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));

        barPaints[0].setColor(getContext().getColor(R.color.nutrition_protein));
        barPaints[1].setColor(getContext().getColor(R.color.nutrition_fat));
        barPaints[2].setColor(getContext().getColor(R.color.nutrition_carbs));
        for (Paint paint : barPaints) {
            paint.setStyle(Paint.Style.FILL);
        }

        emptyPaint.setColor(getContext().getColor(R.color.text_secondary));
        emptyPaint.setTextSize(dp(13));
        emptyPaint.setTextAlign(Paint.Align.CENTER);
        emptyPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));

        tooltipBackgroundPaint.setColor(0xE620231F);
        tooltipBackgroundPaint.setStyle(Paint.Style.FILL);
        tooltipTextPaint.setColor(getContext().getColor(R.color.on_accent));
        tooltipTextPaint.setTextSize(dp(11));
        tooltipTextPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
    }

    public void setData(List<Double> values, List<String> labels) {
        this.values = new ArrayList<>(values);
        this.labels = new ArrayList<>(labels);
        selectedIndex = -1;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float left = dp(38);
        float right = getWidth() - dp(18);
        float top = dp(24);
        float bottom = getHeight() - dp(30);
        if (right <= left || bottom <= top) {
            return;
        }

        double maxData = 0;
        for (Double value : values) {
            if (value != null && value > 0) {
                maxData = Math.max(maxData, value);
            }
        }
        if (maxData <= 0) {
            canvas.drawText(getResources().getString(R.string.nutrition_no_data),
                    (left + right) / 2f,
                    (top + bottom) / 2f,
                    emptyPaint);
            return;
        }

        double maxValue = niceMaximum(maxData);
        for (int i = 0; i < 5; i++) {
            float ratio = i / 4f;
            float y = top + (bottom - top) * ratio;
            canvas.drawLine(left, y, right, y, gridPaint);
            axisTextPaint.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText(formatAxis(maxValue * (1d - ratio)),
                    left - dp(6), y + dp(3.5f), axisTextPaint);
        }

        int count = values.size();
        float slotWidth = (right - left) / Math.max(1, count);
        float barWidth = Math.min(dp(38), slotWidth * 0.48f);
        for (int i = 0; i < count; i++) {
            Double value = values.get(i);
            if (value == null || value <= 0) {
                continue;
            }
            float centerX = left + slotWidth * i + slotWidth / 2f;
            float barTop = bottom - (bottom - top) * (float) (value / maxValue);
            barRect.set(centerX - barWidth / 2f, barTop,
                    centerX + barWidth / 2f, bottom);
            canvas.drawRoundRect(
                    barRect,
                    dp(5),
                    dp(5),
                    barPaints[i % barPaints.length]);
            canvas.drawText(
                    getResources().getString(R.string.chart_nutrition_value, value),
                    centerX,
                    Math.max(top - dp(5), barTop - dp(6)),
                    valueTextPaint);
        }

        axisTextPaint.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < Math.min(labels.size(), count); i++) {
            String label = labels.get(i);
            if (label != null && !label.isEmpty()) {
                float x = left + slotWidth * i + slotWidth / 2f;
                canvas.drawText(label, x, getHeight() - dp(8), axisTextPaint);
            }
        }
        drawTooltip(canvas, left, right, slotWidth);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                touchDownX = event.getX();
                touchDownY = event.getY();
                touchMoved = false;
                return true;
            case MotionEvent.ACTION_MOVE:
                if (Math.abs(event.getX() - touchDownX) > touchSlop
                        || Math.abs(event.getY() - touchDownY) > touchSlop) {
                    touchMoved = true;
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (!touchMoved) {
                    selectIndexAt(event.getX());
                    performClick();
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    private void selectIndexAt(float touchX) {
        float left = dp(38);
        float right = getWidth() - dp(18);
        int count = values.size();
        if (count == 0 || touchX < left || touchX > right) {
            selectedIndex = -1;
            invalidate();
            return;
        }
        float slotWidth = (right - left) / count;
        int index = (int) ((touchX - left) / slotWidth);
        index = Math.max(0, Math.min(count - 1, index));
        Double value = values.get(index);
        selectedIndex = value != null && value > 0 ? index : -1;
        invalidate();
    }

    private void drawTooltip(
            Canvas canvas,
            float left,
            float right,
            float slotWidth) {
        if (selectedIndex < 0 || selectedIndex >= values.size()) {
            return;
        }
        Double value = values.get(selectedIndex);
        if (value == null || value <= 0) {
            return;
        }
        String label = selectedIndex < labels.size() ? labels.get(selectedIndex) : "";
        String text = getResources().getString(
                R.string.chart_tooltip_nutrition, label, value);
        String[] lines = text.split("\n");
        float lineHeight = dp(16);
        float width = 0;
        for (String line : lines) {
            width = Math.max(width, tooltipTextPaint.measureText(line));
        }
        float boxWidth = width + dp(18);
        float boxHeight = lineHeight * lines.length + dp(12);
        float centerX = left + slotWidth * selectedIndex + slotWidth / 2f;
        float boxLeft = Math.max(
                left,
                Math.min(right - boxWidth, centerX - boxWidth / 2f));
        tooltipRect.set(boxLeft, dp(4), boxLeft + boxWidth, dp(4) + boxHeight);
        canvas.drawRoundRect(tooltipRect, dp(8), dp(8), tooltipBackgroundPaint);
        float textY = dp(12) + tooltipTextPaint.getTextSize();
        for (String line : lines) {
            canvas.drawText(line, boxLeft + dp(9), textY, tooltipTextPaint);
            textY += lineHeight;
        }
    }

    private double niceMaximum(double value) {
        double magnitude = Math.pow(10, Math.floor(Math.log10(value)));
        double normalized = value / magnitude;
        double nice;
        if (normalized <= 1) {
            nice = 1;
        } else if (normalized <= 2) {
            nice = 2;
        } else if (normalized <= 5) {
            nice = 5;
        } else {
            nice = 10;
        }
        return nice * magnitude;
    }

    private String formatAxis(double value) {
        if (value >= 10 || Math.abs(value - Math.rint(value)) < 0.01) {
            return String.format(java.util.Locale.CHINA, "%.0f", value);
        }
        return String.format(java.util.Locale.CHINA, "%.1f", value);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
