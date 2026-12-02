package com.weightloss.helper.domain.model;

/**
 * Partial user-profile facts extracted from a DeepSeek tool call.
 */
public final class ProfileUpdate {

    private final String gender;
    private final Integer age;
    private final Double heightCm;
    private final Double currentWeight;
    private final Double targetWeight;
    private final Long targetDate;
    private final Double dailyCalorieLimit;
    private final String activityLevel;
    private final Boolean takingMeds;
    private final Long recordDate;

    public ProfileUpdate(
            String gender,
            Integer age,
            Double heightCm,
            Double currentWeight,
            Double targetWeight,
            Long targetDate,
            Double dailyCalorieLimit,
            String activityLevel,
            Boolean takingMeds,
            Long recordDate) {
        this.gender = gender;
        this.age = age;
        this.heightCm = heightCm;
        this.currentWeight = currentWeight;
        this.targetWeight = targetWeight;
        this.targetDate = targetDate;
        this.dailyCalorieLimit = dailyCalorieLimit;
        this.activityLevel = activityLevel;
        this.takingMeds = takingMeds;
        this.recordDate = recordDate;
    }

    public String getGender() {
        return gender;
    }

    public Integer getAge() {
        return age;
    }

    public Double getHeightCm() {
        return heightCm;
    }

    public Double getCurrentWeight() {
        return currentWeight;
    }

    public Double getTargetWeight() {
        return targetWeight;
    }

    public Long getTargetDate() {
        return targetDate;
    }

    public Double getDailyCalorieLimit() {
        return dailyCalorieLimit;
    }

    public String getActivityLevel() {
        return activityLevel;
    }

    public Boolean getTakingMeds() {
        return takingMeds;
    }

    public Long getRecordDate() {
        return recordDate;
    }
}
