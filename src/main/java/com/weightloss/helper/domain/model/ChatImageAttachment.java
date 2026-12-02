package com.weightloss.helper.domain.model;

/**
 * A locally stored image attached to one persisted chat message.
 */
public final class ChatImageAttachment {

    private final String storageKey;
    private final int sortOrder;

    public ChatImageAttachment(String storageKey, int sortOrder) {
        this.storageKey = storageKey;
        this.sortOrder = sortOrder;
    }

    public String getStorageKey() {
        return storageKey;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
