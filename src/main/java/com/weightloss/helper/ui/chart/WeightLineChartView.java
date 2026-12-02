package com.weightloss.helper.ui.chart;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import com.weightloss.helper.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Dual-line chart showing weight on the left axis and BMI on the right axis.
 */
public final class WeightLineChartView extends View {

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint weightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bmiPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint weightPointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bmiPointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pointCenterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tooltipBackgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tooltipTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final android.graphics.RectF tooltipRect = new android.graphics.RectF();
    private List<Float> weightValues = Collections.emptyList();
    private List<Float> bmiValues = Collections.emptyList();
    private List<String> labels = Collections.emptyList();
    private int selectedIndex = -1;
    private float touchDownX;
    private float touchDownY;
    private boolean touchMoved;
    private final int touchSlop;

    public WeightLineChartView(Context context, AttributeSet attrs) {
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

        weightPaint.setColor(getContext().getColor(R.color.accent));
        weightPaint.setStyle(Paint.Style.STROKE);
        weightPaint.setStrokeWidth(dp(2.5f));
        weightPaint.setStrokeCap(Paint.Cap.ROUND);
        weightPaint.setStrokeJoin(Paint.Join.ROUND);

        bmiPaint.setColor(getContext().getColor(R.color.chart_target));
        bmiPaint.setStyle(Paint.Style.STROKE);
        bmiPaint.setStrokeWidth(dp(2.2f));
        bmiPaint.setStrokeCap(Paint.Cap.ROUND);
        bmiPaint.setStrokeJoin(Paint.Join.ROUND);

        weightPointPaint.setColor(getContext().getColor(R.color.accent));
        weightPointPaint.setStyle(Paint.Style.FILL);
        bmiPointPaint.setColor(getContext().getColor(R.color.chart_target));
        bmiPointPaint.setStyle(Paint.Style.FILL);
        pointCenterPaint.setColor(getContext().getColor(R.color.card));
        pointCenterPaint.setStyle(Paint.Style.FILL);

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

    public void setData(
            List<Float> weightValues,
            List<Float> bmiValues,
            List<String> labels) {
        this.weightValues = new ArrayList<>(weightValues);
        this.bmiValues = new ArrayList<>(bmiValues);
        this.labels = new ArrayList<>(labels);
        selectedIndex = -1;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float left = dp(38);
        float right = getWidth() - dp(42);
        float top = dp(14);
        float bottom = getHeight() - dp(28);
        if (right <= left || bottom <= top) {
            return;
        }

        Range weightRange = valueRange(weightValues);
        Range bmiRange = valueRange(bmiValues);
        if (weightRange == null && bmiRange == null) {
            canvas.drawText(getResources().getString(R.string.chart_no_data),
                    (left + right) / 2f,
                    (top + bottom) / 2f,
                    emptyPaint);
            return;
        }

        for (int i = 0; i < 4; i++) {
            float ratio = i / 3f;
            float y = top + (bottom - top) * ratio;
            canvas.drawLine(left, y, right, y, gridPaint);

            axisTextPaint.setTextAlign(Paint.Align.RIGHT);
            if (weightRange != null) {
                canvas.drawText(format(weightRange.axisValue(ratio)),
                        left - dp(6), y + dp(3.5f), axisTextPaint);
            }

            axisTextPaint.setTextAlign(Paint.Align.LEFT);
            if (bmiRange != null) {
                canvas.drawText(format(bmiRange.axisValue(ratio)),
                        right + dp(6), y + dp(3.5f), axisTextPaint);
            }
        }

        int count = Math.max(weightValues.size(), bmiValues.size());
        float[] xs = new float[count];
        for (int i = 0; i < count; i++) {
            xs[i] = left + (right - left) * i / Math.max(1, count - 1);
        }

        if (weightRange != null) {
            drawSeries(canvas, weightValues, weightRange, xs, top, bottom,
                    weightPaint, weightPointPaint);
        }
        if (bmiRange != null) {
            drawSeries(canvas, bmiValues, bmiRange, xs, top, bottom,
                    bmiPaint, bmiPointPaint);
        }

        axisTextPaint.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < Math.min(labels.size(), count); i++) {
            String label = labels.get(i);
            if (label != null && !label.isEmpty() && shouldShowAxisLabel(i, count)) {
                canvas.drawText(label, xs[i], getHeight() - dp(7), axisTextPaint);
            }
        }
        drawTooltip(canvas, left, right, xs);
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
        float right = getWidth() - dp(42);
        int count = Math.max(weightValues.size(), bmiValues.size());
        if (count == 0 || touchX < left || touchX > right) {
            selectedIndex = -1;
            invalidate();
            return;
        }
        float indexWidth = (right - left) / Math.max(1, count - 1);
        int index = Math.round((touchX - left) / indexWidth);
        index = Math.max(0, Math.min(count - 1, index));
        Float weight = index < weightValues.size() ? weightValues.get(index) : null;
        Float bmi = index < bmiValues.size() ? bmiValues.get(index) : null;
        selectedIndex = weight != null || bmi != null ? index : -1;
        invalidate();
    }

    private void drawTooltip(Canvas canvas, float left, float right, float[] xs) {
        if (selectedIndex < 0 || selectedIndex >= xs.length) {
            return;
        }
        Float weight = selectedIndex < weightValues.size()
                ? weightValues.get(selectedIndex)
                : null;
        Float bmi = selectedIndex < bmiValues.size()
                ? bmiValues.get(selectedIndex)
                : null;
        if (weight == null && bmi == null) {
            return;
        }
        String label = selectedIndex < labels.size() ? labels.get(selectedIndex) : "";
        String text;
        if (weight != null && bmi != null) {
            text = getResources().getString(
                    R.string.chart_tooltip_weight_bmi, label, weight, bmi);
        } else if (weight != null) {
            text = getResources().getString(
                    R.string.chart_tooltip_weight, label, weight);
        } else {
            text = getResources().getString(
                    R.string.chart_tooltip_bmi, label, bmi);
        }
        drawTooltipText(canvas, text, xs[selectedIndex], left, right);
    }

    private void drawTooltipText(
            Canvas canvas,
            String text,
            float centerX,
            float left,
            float right) {
        String[] lines = text.split("\n");
        float lineHeight = dp(16);
        float width = 0;
        for (String line : lines) {
            width = Math.max(width, tooltipTextPaint.measureText(line));
        }
        float boxWidth = width + dp(18);
        float boxHeight = lineHeight * lines.length + dp(12);
        float boxLeft = Math.max(left, Math.min(right - boxWidth, centerX - boxWidth / 2f));
        float boxTop = dp(6);
        tooltipRect.set(boxLeft, boxTop, boxLeft + boxWidth, boxTop + boxHeight);
        canvas.drawRoundRect(tooltipRect, dp(8), dp(8), tooltipBackgroundPaint);
        float textY = boxTop + dp(8) + tooltipTextPaint.getTextSize();
        for (String line : lines) {
            canvas.drawText(line, boxLeft + dp(9), textY, tooltipTextPaint);
            textY += lineHeight;
        }
    }

    private boolean shouldShowAxisLabel(int index, int count) {
        return count <= 7 || index == 0 || index == count - 1 || index % 5 == 0;
    }

    private void drawSeries(
            Canvas canvas,
            List<Float> values,
            Range range,
            float[] xs,
            float top,
            float bottom,
            Paint linePaint,
            Paint pointPaint) {
        path.reset();
        boolean drawing = false;
        for (int i = 0; i < Math.min(values.size(), xs.length); i++) {
            Float value = values.get(i);
            if (value == null) {
                drawing = false;
                continue;
            }
            float ratio = (value - range.min) / (range.max - range.min);
            float y = bottom - (bottom - top) * ratio;
            if (!drawing) {
                path.moveTo(xs[i], y);
                drawing = true;
            } else {
                path.lineTo(xs[i], y);
            }
        }
        canvas.drawPath(path, linePaint);

        for (int i = 0; i < Math.min(values.size(), xs.length); i++) {
            Float value = values.get(i);
            if (value == null) {
                continue;
            }
            float ratio = (value - range.min) / (range.max - range.min);
            float y = bottom - (bottom - top) * ratio;
            canvas.drawCircle(xs[i], y, dp(3.6f), pointPaint);
            canvas.drawCircle(xs[i], y, dp(1.5f), pointCenterPaint);
        }
    }

    private Range valueRange(List<Float> values) {
        float min = Float.MAX_VALUE;
        float max = -Float.MAX_VALUE;
        int count = 0;
        for (Float value : values) {
            if (value != null) {
                min = Math.min(min, value);
                max = Math.max(max, value);
                count++;
            }
        }
        if (count == 0) {
            return null;
        }
        float roundedMin = (float) Math.floor((min - 0.3f) * 2f) / 2f;
        float roundedMax = (float) Math.ceil((max + 0.3f) * 2f) / 2f;
        if (roundedMax <= roundedMin) {
            roundedMax = roundedMin + 1f;
        }
        return new Range(roundedMin, roundedMax);
    }

    private String format(float value) {
        return String.format(Locale.CHINA, "%.1f", value);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private static final class Range {
        private final float min;
        private final float max;

        private Range(float min, float max) {
            this.min = min;
            this.max = max;
        }

        private float axisValue(float ratio) {
            return max - (max - min) * ratio;
        }
    }
}
