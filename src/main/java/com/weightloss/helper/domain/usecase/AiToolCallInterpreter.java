package com.weightloss.helper.domain.usecase;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.weightloss.helper.domain.ai.AiToolInvocation;
import com.weightloss.helper.domain.model.AiTimeContext;
import com.weightloss.helper.domain.model.RecordDraft;
import com.weightloss.helper.domain.model.RecordUpdate;
import com.weightloss.helper.domain.model.ProfileUpdate;

import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Converts validated provider-neutral tool calls into local database drafts.
 */
public final class AiToolCallInterpreter {

    public static final String INSERT_WEIGHT = "insert_weight_record";
    public static final String INSERT_DIET = "insert_diet_record";
    public static final String INSERT_EXERCISE = "insert_exercise_record";
    public static final String UPDATE_WEIGHT = "update_weight_record";
    public static final String UPDATE_DIET = "update_diet_record";
    public static final String UPDATE_EXERCISE = "update_exercise_record";
    public static final String UPDATE_PROFILE = "update_user_profile";

    public List<RecordDraft> interpret(List<AiToolInvocation> toolCalls) {
        return interpret(toolCalls, AiTimeContext.now());
    }

    public List<RecordDraft> interpret(
            List<AiToolInvocation> toolCalls,
            AiTimeContext timeContext) {
        List<RecordDraft> drafts = new ArrayList<>();
        for (AiToolInvocation toolCall : toolCalls) {
            if (toolCall.getFunctionName() == null) {
                continue;
            }
            JsonObject arguments = parseArguments(toolCall.getArgumentsJson());
            if (INSERT_WEIGHT.equals(toolCall.getFunctionName())) {
                drafts.add(parseWeight(arguments, timeContext));
            } else if (INSERT_DIET.equals(toolCall.getFunctionName())) {
                drafts.add(parseDiet(arguments, timeContext));
            } else if (INSERT_EXERCISE.equals(toolCall.getFunctionName())) {
                drafts.add(parseExercise(arguments, timeContext));
            }
        }
        return drafts;
    }

    public List<RecordUpdate> interpretUpdates(List<AiToolInvocation> toolCalls) {
        return interpretUpdates(toolCalls, AiTimeContext.now());
    }

    public List<RecordUpdate> interpretUpdates(
            List<AiToolInvocation> toolCalls,
            AiTimeContext timeContext) {
        List<RecordUpdate> updates = new ArrayList<>();
        for (AiToolInvocation toolCall : toolCalls) {
            if (toolCall.getFunctionName() == null) {
                continue;
            }
            String functionName = toolCall.getFunctionName();
            if (!UPDATE_WEIGHT.equals(functionName)
                    && !UPDATE_DIET.equals(functionName)
                    && !UPDATE_EXERCISE.equals(functionName)) {
                continue;
            }
            JsonObject arguments = parseArguments(toolCall.getArgumentsJson());
            long recordId = requiredLong(arguments, "record_id");
            if (recordId <= 0) {
                throw new IllegalArgumentException("Record ID is invalid.");
            }
            if (UPDATE_WEIGHT.equals(functionName)) {
                RecordDraft draft = parseWeight(arguments, timeContext);
                updates.add(RecordUpdate.weight(
                        recordId, draft.getRecordDate(), draft.getWeight()));
            } else if (UPDATE_DIET.equals(functionName)) {
                RecordDraft draft = parseDiet(arguments, timeContext);
                updates.add(RecordUpdate.diet(
                        recordId,
                        draft.getRecordDate(),
                        draft.getFoodName(),
                        draft.getCalories(),
                        draft.getProtein(),
                        draft.getFat(),
                        draft.getCarbs(),
                        draft.getMealType()));
            } else if (UPDATE_EXERCISE.equals(functionName)) {
                RecordDraft draft = parseExercise(arguments, timeContext);
                updates.add(RecordUpdate.exercise(
                        recordId,
                        draft.getRecordDate(),
                        draft.getActivityName(),
                        draft.getDurationMinutes(),
                        draft.getCaloriesBurned()));
            }
        }
        return updates;
    }

    public ProfileUpdate interpretProfileUpdate(List<AiToolInvocation> toolCalls) {
        return interpretProfileUpdate(toolCalls, AiTimeContext.now());
    }

    public ProfileUpdate interpretProfileUpdate(
            List<AiToolInvocation> toolCalls,
            AiTimeContext timeContext) {
        for (AiToolInvocation toolCall : toolCalls) {
            if (!UPDATE_PROFILE.equals(toolCall.getFunctionName())) {
                continue;
            }
            JsonObject arguments = parseArguments(toolCall.getArgumentsJson());
            String gender = nullableString(arguments, "gender");
            Integer age = nullableInt(arguments, "age");
            Double height = nullableDouble(arguments, "height_cm");
            Double weight = nullableDouble(arguments, "current_weight");
            Double target = nullableDouble(arguments, "target_weight");
            Long targetDate = arguments.has("target_date")
                    ? parseRecordDate(arguments, "target_date", timeContext)
                    : null;
            Double dailyCalorieLimit = nullableDouble(arguments, "daily_calorie_limit");
            String activity = nullableString(arguments, "activity_level");
            Boolean takingMeds = nullableBoolean(arguments, "is_taking_meds");
            Long recordDate = arguments.has("record_date")
                    ? parseRecordDate(arguments, "record_date", timeContext)
                    : null;

            if (gender == null && age == null && height == null && weight == null
                    && target == null && targetDate == null && dailyCalorieLimit == null
                    && activity == null && takingMeds == null) {
                throw new IllegalArgumentException("Profile update is empty.");
            }
            if (age != null && (age < 10 || age > 120)) {
                throw new IllegalArgumentException("Age is outside the supported range.");
            }
            if (height != null && (height < 80 || height > 250)) {
                throw new IllegalArgumentException("Height is outside the supported range.");
            }
            if (weight != null && (weight < 20 || weight > 400)) {
                throw new IllegalArgumentException("Weight is outside the supported range.");
            }
            if (target != null && (target < 20 || target > 400)) {
                throw new IllegalArgumentException("Target weight is outside the supported range.");
            }
            if (dailyCalorieLimit != null
                    && (dailyCalorieLimit < 800 || dailyCalorieLimit > 8000)) {
                throw new IllegalArgumentException("Calorie limit is outside the supported range.");
            }
            return new ProfileUpdate(
                    gender, age, height, weight, target, targetDate,
                    dailyCalorieLimit, activity, takingMeds, recordDate);
        }
        return null;
    }

    private RecordDraft parseWeight(
            JsonObject arguments,
            AiTimeContext timeContext) {
        double weight = requiredDouble(arguments, "weight");
        if (weight < 20 || weight > 400) {
            throw new IllegalArgumentException("Weight is outside the supported range.");
        }
        return RecordDraft.weight(parseRecordDate(arguments, "record_date", timeContext), weight);
    }

    private RecordDraft parseDiet(
            JsonObject arguments,
            AiTimeContext timeContext) {
        String foodName = requiredString(arguments, "food_name").trim();
        if (foodName.isEmpty()) {
            throw new IllegalArgumentException("Food name is missing.");
        }
        String portion = optionalString(arguments, "portion_description").trim();
        if (!portion.isEmpty() && !foodName.contains(portion)) {
            foodName = foodName + "（" + portion + "）";
        }

        double calories = requiredDouble(arguments, "calories");
        if (calories <= 0 || calories > 10000) {
            throw new IllegalArgumentException("Calories are outside the supported range.");
        }
        return RecordDraft.diet(
                parseRecordDate(arguments, "record_date", timeContext),
                foodName,
                calories,
                optionalDouble(arguments, "protein"),
                optionalDouble(arguments, "fat"),
                optionalDouble(arguments, "carbs"),
                optionalString(arguments, "meal_type"));
    }

    private RecordDraft parseExercise(
            JsonObject arguments,
            AiTimeContext timeContext) {
        String activityName = requiredString(arguments, "activity_name").trim();
        if (activityName.isEmpty()) {
            throw new IllegalArgumentException("Activity name is missing.");
        }
        double duration = requiredDouble(arguments, "duration_minutes");
        double calories = requiredDouble(arguments, "calories_burned");
        if (duration <= 0 || duration > 1440 || calories <= 0 || calories > 10000) {
            throw new IllegalArgumentException("Exercise values are outside the supported range.");
        }
        return RecordDraft.exercise(
                parseRecordDate(arguments, "record_date", timeContext),
                activityName,
                duration,
                calories);
    }

    private JsonObject parseArguments(String rawArguments) {
        if (rawArguments == null || rawArguments.trim().isEmpty()) {
            throw new IllegalArgumentException("Function arguments are empty.");
        }
        try {
            JsonElement parsed = JsonParser.parseString(rawArguments);
            if (!parsed.isJsonObject()) {
                throw new IllegalArgumentException("Function arguments are not an object.");
            }
            return parsed.getAsJsonObject();
        } catch (RuntimeException error) {
            throw new IllegalArgumentException("Invalid function arguments.", error);
        }
    }

    private long parseRecordDate(
            JsonObject arguments,
            String fieldName,
            AiTimeContext timeContext) {
        String rawDate = optionalString(arguments, fieldName).trim();
        if (!rawDate.isEmpty()) {
            try {
                return timeContext.resolveRecordDate(rawDate);
            } catch (DateTimeParseException ignored) {
                // Fall back to now when the model returns an unsupported date.
            }
        }
        return timeContext.getEpochMillis();
    }

    private String requiredString(JsonObject object, String key) {
        if (!object.has(key) || object.get(key).isJsonNull()) {
            throw new IllegalArgumentException("Missing field: " + key);
        }
        return object.get(key).getAsString();
    }

    private String optionalString(JsonObject object, String key) {
        if (!object.has(key) || object.get(key).isJsonNull()) {
            return "";
        }
        return object.get(key).getAsString();
    }

    private double requiredDouble(JsonObject object, String key) {
        if (!object.has(key) || object.get(key).isJsonNull()) {
            throw new IllegalArgumentException("Missing field: " + key);
        }
        return object.get(key).getAsDouble();
    }

    private double optionalDouble(JsonObject object, String key) {
        if (!object.has(key) || object.get(key).isJsonNull()) {
            return 0;
        }
        double value = object.get(key).getAsDouble();
        return Math.max(0, value);
    }

    private long requiredLong(JsonObject object, String key) {
        if (!object.has(key) || object.get(key).isJsonNull()) {
            throw new IllegalArgumentException("Missing field: " + key);
        }
        return object.get(key).getAsLong();
    }

    private String nullableString(JsonObject object, String key) {
        if (!object.has(key) || object.get(key).isJsonNull()) {
            return null;
        }
        String value = object.get(key).getAsString().trim();
        return value.isEmpty() ? null : value;
    }

    private Integer nullableInt(JsonObject object, String key) {
        if (!object.has(key) || object.get(key).isJsonNull()) {
            return null;
        }
        return object.get(key).getAsInt();
    }

    private Double nullableDouble(JsonObject object, String key) {
        if (!object.has(key) || object.get(key).isJsonNull()) {
            return null;
        }
        return object.get(key).getAsDouble();
    }

    private Boolean nullableBoolean(JsonObject object, String key) {
        if (!object.has(key) || object.get(key).isJsonNull()) {
            return null;
        }
        return object.get(key).getAsBoolean();
    }
}
