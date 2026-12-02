package com.weightloss.helper.domain.repository;

public interface LocalDataAdminRepository {
    void clearAllData(RepositoryCallback<Void> callback);
}
