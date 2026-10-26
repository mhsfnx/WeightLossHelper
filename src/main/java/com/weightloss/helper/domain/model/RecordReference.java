package com.weightloss.helper.domain.model;

/**
 * Compact recent-record context that lets the AI target an existing row for updates.
 */
public final class RecordReference {

    private final RecordDraft.Type type;
    private final long recordId;
    private final long recordDate;
    private final String description;

    public RecordReference(
            RecordDraft.Type type,
            long recordId,
            long recordDate,
            String description) {
        this.type = type;
        this.recordId = recordId;
        this.recordDate = recordDate;
        this.description = description;
    }

    public RecordDraft.Type getType() {
        return type;
    }

    public long getRecordId() {
        return recordId;
    }

    public long getRecordDate() {
        return recordDate;
    }

    public String getDescription() {
        return description;
    }
}
