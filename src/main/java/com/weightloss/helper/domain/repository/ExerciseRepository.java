package com.weightloss.helper.domain.repository;

import com.weightloss.helper.domain.model.ExerciseEntry;

import java.util.List;

public interface ExerciseRepository {

    void saveExercise(ExerciseEntry entry, RepositoryCallback<Long> callback);

    void loadExercises(
            long startInclusive,
            long endExclusive,
            RepositoryCallback<List<ExerciseEntry>> callback);
}
