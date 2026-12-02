package com.weightloss.helper.domain.repository;

import com.weightloss.helper.domain.model.UserProfile;
import com.weightloss.helper.domain.model.WeightEntry;

public interface ProfileRepository {

    void loadProfile(RepositoryCallback<UserProfile> callback);

    void saveProfile(UserProfile profile, RepositoryCallback<Long> callback);

    void saveProfileAndWeight(
            UserProfile profile,
            WeightEntry weight,
            RepositoryCallback<Void> callback);
}
