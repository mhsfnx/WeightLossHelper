package com.weightloss.helper.ui.record;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.weightloss.helper.R;
import com.weightloss.helper.domain.model.DietEntry;
import com.weightloss.helper.domain.model.ExerciseEntry;
import com.weightloss.helper.domain.model.UserProfile;
import com.weightloss.helper.domain.model.WeightEntry;
import com.weightloss.helper.domain.repository.DietRepository;
import com.weightloss.helper.domain.repository.ExerciseRepository;
import com.weightloss.helper.domain.repository.NutritionRepository;
import com.weightloss.helper.domain.repository.ProfileRepository;
import com.weightloss.helper.domain.repository.WeightRepository;
import com.weightloss.helper.ui.chart.CalorieBarChartView;
import com.weightloss.helper.ui.chart.ExerciseBarChartView;
import com.weightloss.helper.ui.chart.WeightLineChartView;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Connects the record screen to Room-backed profile, weight, and diet data.
 */
public final class RecordScreenController {

    private static final int RANGE_DAYS_WEEK = 7;
    private static final int RANGE_DAYS_MONTH = 30;
    private static final double DEFAULT_CALORIE_TARGET = 1800;
    private static final double[] ACTIVITY_FACTORS = {1.2, 1.375, 1.55, 1.725};
    private static final DateTimeFormatter DAY_LABEL_FORMAT =
            DateTimeFormatter.ofPattern("M/d", Locale.CHINA);

    private final Activity activity;
    private final ProfileRepository profileRepository;
    private final WeightRepository weightRepository;
    private final DietRepository dietRepository;
    private final ExerciseRepository exerciseRepository;
    private final NutritionChartController nutritionChartController;
    private final TextView currentWeight;
    private final TextView currentBmi;
    private final TextView currentBmr;
    private final TextView targetWeightValue;
    private final TextView targetDateValue;
    private final TextView dailyCalorieValue;
    private final TextView profileSummary;
    private final WeightLineChartView weightChart;
    private final CalorieBarChartView calorieChart;
    private final ExerciseBarChartView exerciseChart;
    private final TextView weightWeek;
    private final TextView weightMonth;
    private final TextView calorieWeek;
    private final TextView calorieMonth;
    private final TextView exerciseWeek;
    private final TextView exerciseMonth;

    private UserProfile profile;
    private WeightEntry latestWeight;
    private boolean weightShowMonth;
    private boolean calorieShowMonth;
    private boolean exerciseShowMonth;
    private int summaryToken;
    private int weightToken;
    private int calorieToken;
    private int exerciseToken;

    public RecordScreenController(
            Activity activity,
            ProfileRepository profileRepository,
            WeightRepository weightRepository,
            DietRepository dietRepository,
            ExerciseRepository exerciseRepository,
            NutritionRepository nutritionRepository,
            View root) {
        this.activity = activity;
        this.profileRepository = profileRepository;
        this.weightRepository = weightRepository;
        this.dietRepository = dietRepository;
        this.exerciseRepository = exerciseRepository;
        nutritionChartController = new NutritionChartController(
                activity,
                nutritionRepository,
                root);
        currentWeight = root.findViewById(R.id.current_weight);
        currentBmi = root.findViewById(R.id.current_bmi);
        currentBmr = root.findViewById(R.id.current_bmr);
        targetWeightValue = root.findViewById(R.id.target_weight_value);
        targetDateValue = root.findViewById(R.id.target_date_value);
        dailyCalorieValue = root.findViewById(R.id.daily_calorie_value);
        profileSummary = root.findViewById(R.id.profile_summary);
        weightChart = root.findViewById(R.id.weight_chart);
        calorieChart = root.findViewById(R.id.calorie_chart);
        exerciseChart = root.findViewById(R.id.exercise_chart);
        weightWeek = root.findViewById(R.id.weight_week);
        weightMonth = root.findViewById(R.id.weight_month);
        calorieWeek = root.findViewById(R.id.calorie_week);
        calorieMonth = root.findViewById(R.id.calorie_month);
        exerciseWeek = root.findViewById(R.id.exercise_week);
        exerciseMonth = root.findViewById(R.id.exercise_month);

        root.findViewById(R.id.record_edit).setOnClickListener(view -> showEditDialog());
        setupRangeControls();
    }

    public void refresh() {
        int currentSummaryToken = ++summaryToken;
        loadProfile(currentSummaryToken);
        loadExerciseSeries(++exerciseToken);
        nutritionChartController.refresh();
    }

    private void setupRangeControls() {
        weightWeek.setOnClickListener(view -> {
            if (weightShowMonth) {
                weightShowMonth = false;
                styleToggle(weightWeek, weightMonth);
                loadWeightSeries(++weightToken);
            }
        });
        weightMonth.setOnClickListener(view -> {
            if (!weightShowMonth) {
                weightShowMonth = true;
                styleToggle(weightMonth, weightWeek);
                loadWeightSeries(++weightToken);
            }
        });
        calorieWeek.setOnClickListener(view -> {
            if (calorieShowMonth) {
                calorieShowMonth = false;
                styleToggle(calorieWeek, calorieMonth);
                loadCalorieSeries(++calorieToken);
            }
        });
        calorieMonth.setOnClickListener(view -> {
            if (!calorieShowMonth) {
                calorieShowMonth = true;
                styleToggle(calorieMonth, calorieWeek);
                loadCalorieSeries(++calorieToken);
            }
        });
        exerciseWeek.setOnClickListener(view -> {
            if (exerciseShowMonth) {
                exerciseShowMonth = false;
                styleToggle(exerciseWeek, exerciseMonth);
                loadExerciseSeries(++exerciseToken);
            }
        });
        exerciseMonth.setOnClickListener(view -> {
            if (!exerciseShowMonth) {
                exerciseShowMonth = true;
                styleToggle(exerciseMonth, exerciseWeek);
                loadExerciseSeries(++exerciseToken);
            }
        });
    }

    private void styleToggle(TextView selected, TextView other) {
        selected.setBackgroundResource(R.drawable.bg_toggle_selected);
        selected.setTextColor(activity.getColor(R.color.on_accent));
        other.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        other.setTextColor(activity.getColor(R.color.text_secondary));
    }

    private void loadProfile(int token) {
        profileRepository.loadProfile((loaded, error) -> {
            if (token != summaryToken) {
                return;
            }
            profile = error == null ? loaded : null;
            renderProfile();
            loadLatestWeight(token);
            loadWeightSeries(++weightToken);
            loadCalorieSeries(++calorieToken);
        });
    }

    private void loadLatestWeight(int token) {
        weightRepository.loadLatestWeight((loaded, error) -> {
            if (token != summaryToken) {
                return;
            }
            latestWeight = error == null ? loaded : null;
            renderProfile();
        });
    }

    private void renderProfile() {
        double weight = latestWeight == null ? -1 : latestWeight.getWeight();
        if (weight > 0) {
            currentWeight.setText(activity.getString(
                    R.string.record_weight_value, weight));
        } else {
            currentWeight.setText(R.string.record_weight_unit);
        }

        if (profile == null
                || profile.getGender() == null
                || profile.getGender().isEmpty()) {
            currentBmi.setText(R.string.record_bmi_value);
            currentBmr.setText(R.string.record_bmr_value);
            profileSummary.setText(R.string.record_profile_empty);
            renderGoal();
            return;
        }

        if (weight > 0 && profile.getHeightCm() > 0) {
            double heightMeters = profile.getHeightCm() / 100d;
            double bmi = weight / (heightMeters * heightMeters);
            currentBmi.setText(activity.getString(
                    R.string.record_bmi_value_format, bmi));
        } else {
            currentBmi.setText(R.string.record_bmi_value);
        }
        if (profile.getBmr() > 0) {
            currentBmr.setText(activity.getString(
                    R.string.record_bmr_format, profile.getBmr()));
        } else {
            currentBmr.setText(R.string.record_bmr_value);
        }
        profileSummary.setText(activity.getString(
                R.string.record_profile_format,
                profile.getGender(),
                profile.getHeightCm(),
                profile.getAge()));
        renderGoal();
    }

    private void renderGoal() {
        if (profile == null) {
            targetWeightValue.setText(R.string.record_goal_empty);
            targetDateValue.setText(R.string.record_goal_date_empty);
            dailyCalorieValue.setText(R.string.record_goal_empty);
            return;
        }
        if (profile.getTargetWeight() > 0) {
            targetWeightValue.setText(activity.getString(
                    R.string.record_goal_weight_value, profile.getTargetWeight()));
        } else {
            targetWeightValue.setText(R.string.record_goal_empty);
        }
        if (profile.getTargetDate() > 0) {
            targetDateValue.setText(Instant.ofEpochMilli(profile.getTargetDate())
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                    .format(DateTimeFormatter.ISO_DATE));
        } else {
            targetDateValue.setText(R.string.record_goal_date_empty);
        }
        if (profile.getDailyCalorieLimit() > 0) {
            dailyCalorieValue.setText(activity.getString(
                    R.string.record_goal_calories_value, profile.getDailyCalorieLimit()));
        } else {
            dailyCalorieValue.setText(R.string.record_goal_empty);
        }
    }

    private void loadWeightSeries(int token) {
        DateRange range = dateRange(weightShowMonth ? RANGE_DAYS_MONTH : RANGE_DAYS_WEEK);
        weightRepository.loadWeights(range.startMillis, range.endMillis, (records, error) -> {
            if (token != weightToken) {
                return;
            }
            List<Float> values = emptyValues(range.days);
            List<Float> bmiValues = emptyValues(range.days);
            List<String> labels = buildLabels(range);
            if (error == null && records != null) {
                Map<LocalDate, WeightEntry> latestByDay = new HashMap<>();
                for (WeightEntry record : records) {
                    LocalDate date = toLocalDate(record.getRecordDate());
                    WeightEntry existing = latestByDay.get(date);
                    if (existing == null
                            || record.getRecordDate() >= existing.getRecordDate()) {
                        latestByDay.put(date, record);
                    }
                }
                for (int i = 0; i < range.days; i++) {
                    LocalDate date = range.startDate.plusDays(i);
                    WeightEntry record = latestByDay.get(date);
                    if (record != null) {
                        values.set(i, (float) record.getWeight());
                        if (profile != null && profile.getHeightCm() > 0) {
                            double heightMeters = profile.getHeightCm() / 100d;
                            bmiValues.set(i,
                                    (float) (record.getWeight()
                                            / (heightMeters * heightMeters)));
                        }
                    }
                }
            }
            weightChart.setData(values, bmiValues, labels);
        });
    }

    private void loadCalorieSeries(int token) {
        DateRange range = dateRange(calorieShowMonth ? RANGE_DAYS_MONTH : RANGE_DAYS_WEEK);
        dietRepository.loadDiets(range.startMillis, range.endMillis, (records, error) -> {
            if (token != calorieToken) {
                return;
            }
            List<Double> values = emptyDoubleValues(range.days);
            List<String> labels = buildLabels(range);
            if (error == null && records != null) {
                Map<LocalDate, Double> totals = new HashMap<>();
                for (DietEntry record : records) {
                    LocalDate date = toLocalDate(record.getRecordDate());
                    Double current = totals.get(date);
                    totals.put(date, (current == null ? 0 : current) + record.getCalories());
                }
                for (int i = 0; i < range.days; i++) {
                    Double total = totals.get(range.startDate.plusDays(i));
                    values.set(i, total == null ? 0d : total);
                }
            }
            double target = profile != null && profile.getDailyCalorieLimit() > 0
                    ? profile.getDailyCalorieLimit()
                    : DEFAULT_CALORIE_TARGET;
            calorieChart.setData(values, labels, target);
        });
    }

    private void loadExerciseSeries(int token) {
        DateRange range = dateRange(exerciseShowMonth ? RANGE_DAYS_MONTH : RANGE_DAYS_WEEK);
        exerciseRepository.loadExercises(range.startMillis, range.endMillis, (records, error) -> {
            if (token != exerciseToken) {
                return;
            }
            List<Double> values = emptyDoubleValues(range.days);
            List<String> labels = buildLabels(range);
            if (error == null && records != null) {
                Map<LocalDate, Double> totals = new HashMap<>();
                for (ExerciseEntry record : records) {
                    LocalDate date = toLocalDate(record.getRecordDate());
                    Double current = totals.get(date);
                    totals.put(date,
                            (current == null ? 0 : current) + record.getCaloriesBurned());
                }
                for (int i = 0; i < range.days; i++) {
                    Double total = totals.get(range.startDate.plusDays(i));
                    values.set(i, total == null ? 0d : total);
                }
            }
            exerciseChart.setData(values, labels);
        });
    }

    private void showEditDialog() {
        View content = LayoutInflater.from(activity)
                .inflate(R.layout.dialog_edit_profile, null, false);
        Spinner genderSpinner = content.findViewById(R.id.input_gender);
        Spinner activitySpinner = content.findViewById(R.id.input_activity);
        EditText ageInput = content.findViewById(R.id.input_age);
        EditText heightInput = content.findViewById(R.id.input_height);
        EditText currentWeightInput = content.findViewById(R.id.input_current_weight);
        EditText targetWeightInput = content.findViewById(R.id.input_target_weight);
        EditText targetDateInput = content.findViewById(R.id.input_target_date);
        EditText dailyCalorieInput = content.findViewById(R.id.input_daily_calorie);
        CheckBox takingMedsInput = content.findViewById(R.id.input_taking_meds);

        ArrayAdapter<CharSequence> genderAdapter = ArrayAdapter.createFromResource(
                activity,
                R.array.profile_genders,
                android.R.layout.simple_spinner_item);
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        genderSpinner.setAdapter(genderAdapter);

        ArrayAdapter<CharSequence> activityAdapter = ArrayAdapter.createFromResource(
                activity,
                R.array.profile_activity_levels,
                android.R.layout.simple_spinner_item);
        activityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        activitySpinner.setAdapter(activityAdapter);

        if (profile != null) {
            genderSpinner.setSelection(findSelection(genderAdapter, profile.getGender()));
            activitySpinner.setSelection(findSelection(activityAdapter, profile.getActivityLevel()));
            ageInput.setText(profile.getAge() > 0 ? String.valueOf(profile.getAge()) : "");
            heightInput.setText(profile.getHeightCm() > 0 ? plain(profile.getHeightCm()) : "");
            targetWeightInput.setText(
                    profile.getTargetWeight() > 0 ? plain(profile.getTargetWeight()) : "");
            targetDateInput.setText(profile.getTargetDate() > 0
                    ? Instant.ofEpochMilli(profile.getTargetDate())
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                    .format(DateTimeFormatter.ISO_DATE)
                    : "");
            dailyCalorieInput.setText(profile.getDailyCalorieLimit() > 0
                    ? String.format(Locale.CHINA, "%.0f", profile.getDailyCalorieLimit())
                    : "");
            takingMedsInput.setChecked(profile.isTakingMeds());
        }
        double initialWeight = latestWeight != null
                ? latestWeight.getWeight()
                : (profile != null ? profile.getStartWeight() : 0);
        currentWeightInput.setText(initialWeight > 0 ? plain(initialWeight) : "");

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(R.string.profile_edit_title)
                .setView(content)
                .setNegativeButton(R.string.profile_cancel, null)
                .setPositiveButton(R.string.profile_save, null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    int age;
                    double height;
                    double weight;
                    double targetWeight;
                    long targetDate;
                    double dailyCalorieLimit;
                    try {
                        age = Integer.parseInt(ageInput.getText().toString().trim());
                        height = Double.parseDouble(heightInput.getText().toString().trim());
                        weight = Double.parseDouble(
                                currentWeightInput.getText().toString().trim());
                        targetWeight = Double.parseDouble(
                                targetWeightInput.getText().toString().trim());
                        String targetDateText = targetDateInput.getText().toString().trim();
                        if (targetDateText.isEmpty()) {
                            targetDate = 0;
                        } else {
                            LocalDate date = LocalDate.parse(targetDateText);
                            if (date.isBefore(LocalDate.now())) {
                                throw new IllegalStateException();
                            }
                            targetDate = date.atStartOfDay(ZoneId.systemDefault())
                                    .toInstant()
                                    .toEpochMilli();
                        }
                        String calorieText = dailyCalorieInput.getText().toString().trim();
                        dailyCalorieLimit = calorieText.isEmpty()
                                ? 0
                                : Double.parseDouble(calorieText);
                    } catch (NumberFormatException error) {
                        toast(R.string.profile_invalid_number);
                        return;
                    } catch (DateTimeParseException | IllegalStateException error) {
                        toast(R.string.profile_invalid_target);
                        return;
                    }

                    if (age < 10 || age > 120
                            || height < 80 || height > 250
                            || weight < 20 || weight > 400
                            || targetWeight < 20 || targetWeight > 400
                            || (dailyCalorieLimit != 0
                            && (dailyCalorieLimit < 800 || dailyCalorieLimit > 8000))) {
                        toast(dailyCalorieLimit < 800 && dailyCalorieLimit != 0
                                || dailyCalorieLimit > 8000
                                ? R.string.profile_invalid_target
                                : R.string.profile_out_of_range);
                        return;
                    }

                    String gender = String.valueOf(genderSpinner.getSelectedItem());
                    int activityIndex = activitySpinner.getSelectedItemPosition();
                    String activityLevel = String.valueOf(
                            activitySpinner.getSelectedItem());
                    long now = System.currentTimeMillis();
                    double bmr = calculateBmr(gender, weight, height, age);
                    double tdee = bmr
                            * ACTIVITY_FACTORS[Math.max(0, Math.min(
                            ACTIVITY_FACTORS.length - 1, activityIndex))];
                    UserProfile updated = new UserProfile(
                            UserProfile.SINGLE_PROFILE_ID,
                            gender,
                            age,
                            height,
                            profile != null && profile.getStartWeight() > 0
                                    ? profile.getStartWeight()
                                    : weight,
                            targetWeight,
                            targetDate,
                            dailyCalorieLimit,
                            activityLevel,
                            takingMedsInput.isChecked(),
                            bmr,
                            tdee,
                            now);
                    WeightEntry weightRecord = new WeightEntry(0L, weight, now, now);

                    View saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
                    saveButton.setEnabled(false);
                    profileRepository.saveProfileAndWeight(
                            updated, weightRecord, (result, error) -> {
                        if (activity.isFinishing() || activity.isDestroyed()) {
                            return;
                        }
                        saveButton.setEnabled(true);
                        if (error != null) {
                            toast(R.string.profile_save_failed);
                            return;
                        }
                        profile = updated;
                        latestWeight = weightRecord;
                        dialog.dismiss();
                        toast(R.string.profile_saved);
                        refresh();
                    });
                }));
        dialog.show();
    }

    private double calculateBmr(String gender, double weight, double height, int age) {
        double genderOffset = "女".equals(gender) ? -161d : 5d;
        return 10d * weight + 6.25d * height - 5d * age + genderOffset;
    }

    private int findSelection(ArrayAdapter<CharSequence> adapter, String value) {
        if (value == null) {
            return 0;
        }
        for (int i = 0; i < adapter.getCount(); i++) {
            if (value.contentEquals(adapter.getItem(i))) {
                return i;
            }
        }
        return 0;
    }

    private DateRange dateRange(int days) {
        ZoneId zone = ZoneId.systemDefault();
        LocalDate endDate = LocalDate.now(zone);
        LocalDate startDate = endDate.minusDays(days - 1L);
        long startMillis = startDate.atStartOfDay(zone).toInstant().toEpochMilli();
        long endMillis = endDate.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli();
        return new DateRange(startDate, startMillis, endMillis, days);
    }

    private LocalDate toLocalDate(long timestamp) {
        return Instant.ofEpochMilli(timestamp)
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    private List<String> buildLabels(DateRange range) {
        List<String> labels = new ArrayList<>(range.days);
        for (int i = 0; i < range.days; i++) {
            labels.add(range.startDate.plusDays(i).format(DAY_LABEL_FORMAT));
        }
        return labels;
    }

    private List<Float> emptyValues(int count) {
        List<Float> values = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            values.add(null);
        }
        return values;
    }

    private List<Double> emptyDoubleValues(int count) {
        List<Double> values = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            values.add(0d);
        }
        return values;
    }

    private String plain(double value) {
        return String.format(Locale.CHINA, "%.1f", value);
    }

    private void toast(int stringResource) {
        Toast.makeText(activity, stringResource, Toast.LENGTH_SHORT).show();
    }

    private static final class DateRange {
        private final LocalDate startDate;
        private final long startMillis;
        private final long endMillis;
        private final int days;

        private DateRange(LocalDate startDate, long startMillis, long endMillis, int days) {
            this.startDate = startDate;
            this.startMillis = startMillis;
            this.endMillis = endMillis;
            this.days = days;
        }
    }
}
