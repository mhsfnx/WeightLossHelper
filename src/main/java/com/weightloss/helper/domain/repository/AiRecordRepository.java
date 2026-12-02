package com.weightloss.helper.domain.repository;

import com.weightloss.helper.domain.model.ProfileUpdate;
import com.weightloss.helper.domain.model.RecordDraft;
import com.weightloss.helper.domain.model.RecordUpdate;

import java.util.List;

/**
 * Cross-record transaction boundary for AI-issued mutations.
 */
public interface AiRecordRepository {

    void applyOperations(
            List<RecordDraft> inserts,
            List<RecordUpdate> updates,
            ProfileUpdate profileUpdate,
            RepositoryCallback<Void> callback);
}
