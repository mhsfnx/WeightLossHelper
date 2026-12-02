package com.weightloss.helper.domain.model;

/**
 * App-facing weight record.
 */
public final class WeightEntry {

    private final long id;
    private final double weight;
    private final long recordDate;
    private final long createdAt;

    public WeightEntry(long id, double weight, long recordDate, long createdAt) {
        this.id = id;
        this.weight = weight;
        this.recordDate = recordDate;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public double getWeight() {
        return weight;
    }

    public long getRecordDate() {
        return recordDate;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}
