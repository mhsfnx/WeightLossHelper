package com.weightloss.helper.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * One measured body-weight value.
 */
@Entity(
        tableName = "weight_records",
        indices = {@Index(value = "record_date")})
public final class WeightRecordEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public double weight;

    @ColumnInfo(name = "record_date")
    public long recordDate;

    @ColumnInfo(name = "created_at")
    public long createdAt;
}
