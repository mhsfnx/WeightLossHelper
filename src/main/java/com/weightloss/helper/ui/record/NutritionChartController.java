package com.weightloss.helper.ui.record;

import android.app.Activity;
import android.view.View;
import android.widget.TextView;

import com.weightloss.helper.R;
import com.weightloss.helper.domain.model.NutritionSummary;
import com.weightloss.helper.domain.repository.NutritionRepository;
import com.weightloss.helper.ui.chart.NutritionBarChartView;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;

/**
 * Owns the today/week range and rendering of the nutrition summary chart.
 */
public final class NutritionChartController {

    private final Activity activity;
    private final NutritionRepository repository;
    private final NutritionBarChartView chart;
    private final TextView todayToggle;
    private final TextView weekToggle;
    private boolean showWeek;
    private int requestToken;

    public NutritionChartController(
            Activity activity,
            NutritionRepository repository,
            View root) {
        this.activity = activity;
        this.repository = repository;
        chart = root.findViewById(R.id.nutrition_chart);
        todayToggle = root.findViewById(R.id.nutrition_today);
        weekToggle = root.findViewById(R.id.nutrition_week);
        setupRangeControls();
    }

    public void refresh() {
        load(++requestToken);
    }

    private void setupRangeControls() {
        todayToggle.setOnClickListener(view -> {
            if (showWeek) {
                showWeek = false;
                styleToggle(todayToggle, weekToggle);
                refresh();
            }
        });
        weekToggle.setOnClickListener(view -> {
            if (!showWeek) {
                showWeek = true;
                styleToggle(weekToggle, todayToggle);
                refresh();
            }
        });
    }

    private void load(int token) {
        ZoneId zone = ZoneId.systemDefault();
        LocalDate today = LocalDate.now(zone);
        LocalDate startDate = showWeek ? today.minusDays(6) : today;
        long startMillis = startDate.atStartOfDay(zone).toInstant().toEpochMilli();
        long endMillis = today.plusDays(1)
                .atStartOfDay(zone)
                .toInstant()
                .toEpochMilli();
        repository.loadSummary(startMillis, endMillis, (summary, error) -> {
            if (token != requestToken
                    || activity.isFinishing()
                    || activity.isDestroyed()) {
                return;
            }
            NutritionSummary result = error == null && summary != null
                    ? summary
                    : NutritionSummary.empty();
            chart.setData(
                    Arrays.asList(
                            result.getProteinGrams(),
                            result.getFatGrams(),
                            result.getCarbsGrams()),
                    Arrays.asList(
                            activity.getString(R.string.nutrition_protein),
                            activity.getString(R.string.nutrition_fat),
                            activity.getString(R.string.nutrition_carbs)));
        });
    }

    private void styleToggle(TextView selected, TextView other) {
        selected.setBackgroundResource(R.drawable.bg_toggle_selected);
        selected.setTextColor(activity.getColor(R.color.on_accent));
        other.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        other.setTextColor(activity.getColor(R.color.text_secondary));
    }
}
