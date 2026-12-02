package com.weightloss.helper.domain.usecase;

import com.weightloss.helper.domain.model.ProfileUpdate;
import com.weightloss.helper.domain.model.RecordDraft;
import com.weightloss.helper.domain.model.RecordUpdate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Validated operations produced from provider-neutral tool invocations.
 */
public final class ToolExecutionResult {

    private final List<RecordDraft> inserts;
    private final List<RecordUpdate> updates;
    private final ProfileUpdate profileUpdate;

    public ToolExecutionResult(
            List<RecordDraft> inserts,
            List<RecordUpdate> updates,
            ProfileUpdate profileUpdate) {
        this.inserts = new ArrayList<>(inserts);
        this.updates = new ArrayList<>(updates);
        this.profileUpdate = profileUpdate;
    }

    public List<RecordDraft> getInserts() {
        return Collections.unmodifiableList(inserts);
    }

    public List<RecordUpdate> getUpdates() {
        return Collections.unmodifiableList(updates);
    }

    public ProfileUpdate getProfileUpdate() {
        return profileUpdate;
    }

    public boolean hasActions() {
        return !inserts.isEmpty() || !updates.isEmpty() || profileUpdate != null;
    }
}
