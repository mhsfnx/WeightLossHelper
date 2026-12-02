package com.weightloss.helper.domain.repository;

/**
 * Common asynchronous result callback used at repository boundaries.
 */
public interface RepositoryCallback<T> {
    void onComplete(T result, Throwable error);
}
