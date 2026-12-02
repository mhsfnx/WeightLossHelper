package com.weightloss.helper.domain.model;

/**
 * App-facing user profile, independent of Room.
 */
public final class UserProfile {

    public static final long SINGLE_PROFILE_ID = 1L;

    private final long id;
    private final String gender;
    private final int age;
    private final double heightCm;
    private final double startWeight;
    private final double targetWeight;
    private final long targetDate;
    private final double dailyCalorieLimit;
    private final String activityLevel;
    private final boolean takingMeds;
    private final double bmr;
    private final double tdee;
    private final long updatedAt;

    public UserProfile(
            long id,
            String gender,
            int age,
            double heightCm,
            double startWeight,
            double targetWeight,
            long targetDate,
            double dailyCalorieLimit,
            String activityLevel,
            boolean takingMeds,
            double bmr,
            double tdee,
            long updatedAt) {
        this.id = id;
        this.gender = gender;
        this.age = age;
        this.heightCm = heightCm;
        this.startWeight = startWeight;
        this.targetWeight = targetWeight;
        this.targetDate = targetDate;
        this.dailyCalorieLimit = dailyCalorieLimit;
        this.activityLevel = activityLevel;
        this.takingMeds = takingMeds;
        this.bmr = bmr;
        this.tdee = tdee;
        this.updatedAt = updatedAt;
    }

    public long getId() {
        return id;
    }

    public String getGender() {
        return gender;
    }

    public int getAge() {
        return age;
    }

    public double getHeightCm() {
        return heightCm;
    }

    public double getStartWeight() {
        return startWeight;
    }

    public double getTargetWeight() {
        return targetWeight;
    }

    public long getTargetDate() {
        return targetDate;
    }

    public double getDailyCalorieLimit() {
        return dailyCalorieLimit;
    }

    public String getActivityLevel() {
        return activityLevel;
    }

    public boolean isTakingMeds() {
        return takingMeds;
    }

    public double getBmr() {
        return bmr;
    }

    public double getTdee() {
        return tdee;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }
}
