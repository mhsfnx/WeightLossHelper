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
    private final String activityLevel;
    private final Boolean takingMeds;
    private final Long recordDate;

    public ProfileUpdate(
            String gender,
            Integer age,
            Double heightCm,
            Double currentWeight,
            Double targetWeight,
            String activityLevel,
            Boolean takingMeds,
            Long recordDate) {
        this.gender = gender;
        this.age = age;
        this.heightCm = heightCm;
        this.currentWeight = currentWeight;
        this.targetWeight = targetWeight;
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
