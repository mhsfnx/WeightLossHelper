package com.weightloss.helper.app;

import android.content.Context;

import com.weightloss.helper.data.local.ApiKeyStore;
import com.weightloss.helper.data.local.AiModelPreferences;
import com.weightloss.helper.data.local.storage.ChatImageStore;
import com.weightloss.helper.data.local.storage.LocalChatImageStore;
import com.weightloss.helper.data.remote.ai.DeepSeekTextAiService;
import com.weightloss.helper.data.remote.ai.QwenVisionAiService;
import com.weightloss.helper.data.repository.DeepSeekBalanceRepository;
import com.weightloss.helper.data.repository.DeepSeekChatRepository;
import com.weightloss.helper.data.repository.QwenVisionRepository;
import com.weightloss.helper.data.repository.AiRecordRepositoryImpl;
import com.weightloss.helper.data.repository.ChatRepositoryImpl;
import com.weightloss.helper.data.repository.DietRepositoryImpl;
import com.weightloss.helper.data.repository.ExerciseRepositoryImpl;
import com.weightloss.helper.data.repository.FoodPreferenceRepositoryImpl;
import com.weightloss.helper.data.repository.LocalDataAdminRepositoryImpl;
import com.weightloss.helper.data.repository.NutritionRepositoryImpl;
import com.weightloss.helper.data.repository.ProfileRepositoryImpl;
import com.weightloss.helper.data.repository.WeightRepositoryImpl;
import com.weightloss.helper.domain.repository.AiRecordRepository;
import com.weightloss.helper.domain.repository.ChatRepository;
import com.weightloss.helper.domain.repository.DietRepository;
import com.weightloss.helper.domain.repository.ExerciseRepository;
import com.weightloss.helper.domain.repository.FoodPreferenceRepository;
import com.weightloss.helper.domain.repository.LocalDataAdminRepository;
import com.weightloss.helper.domain.repository.NutritionRepository;
import com.weightloss.helper.domain.repository.ProfileRepository;
import com.weightloss.helper.domain.repository.WeightRepository;
import com.weightloss.helper.domain.usecase.AiToolCallInterpreter;
import com.weightloss.helper.domain.usecase.AiToolExecutor;

/**
 * Minimal manual dependency container for app repositories and credential storage.
 */
public final class AppContainer {

    private final ProfileRepository profileRepository;
    private final WeightRepository weightRepository;
    private final DietRepository dietRepository;
    private final ExerciseRepository exerciseRepository;
    private final ChatRepository chatRepository;
    private final FoodPreferenceRepository foodPreferenceRepository;
    private final AiRecordRepository aiRecordRepository;
    private final LocalDataAdminRepository localDataAdminRepository;
    private final NutritionRepository nutritionRepository;
    private final ChatImageStore chatImageStore;
    private final DeepSeekBalanceRepository deepSeekBalanceRepository;
    private final ApiKeyStore apiKeyStore;
    private final AiModelPreferences aiModelPreferences;
    private final AiModelRegistry aiModelRegistry;
    private final AiToolExecutor aiToolExecutor;

    public AppContainer(Context context) {
        Context appContext = context.getApplicationContext();
        apiKeyStore = new ApiKeyStore(appContext);
        aiModelPreferences = new AiModelPreferences(appContext);
        chatImageStore = new LocalChatImageStore(appContext);
        profileRepository = new ProfileRepositoryImpl(appContext);
        weightRepository = new WeightRepositoryImpl(appContext);
        dietRepository = new DietRepositoryImpl(appContext);
        exerciseRepository = new ExerciseRepositoryImpl(appContext);
        nutritionRepository = new NutritionRepositoryImpl(appContext);
        chatRepository = new ChatRepositoryImpl(appContext);
        foodPreferenceRepository = new FoodPreferenceRepositoryImpl(appContext);
        aiRecordRepository = new AiRecordRepositoryImpl(appContext);
        localDataAdminRepository = new LocalDataAdminRepositoryImpl(
                appContext,
                chatImageStore,
                apiKeyStore,
                aiModelPreferences);
        DeepSeekChatRepository deepSeekChatRepository = new DeepSeekChatRepository();
        deepSeekBalanceRepository = new DeepSeekBalanceRepository();
        QwenVisionRepository qwenVisionRepository = new QwenVisionRepository(appContext);
        aiModelRegistry = new AiModelRegistry();
        aiModelRegistry.registerTextService(
                new DeepSeekTextAiService(deepSeekChatRepository));
        aiModelRegistry.registerVisionService(
                new QwenVisionAiService(qwenVisionRepository));
        aiToolExecutor = new AiToolExecutor(
                new AiToolCallInterpreter(), aiRecordRepository);
    }

    public ProfileRepository profileRepository() {
        return profileRepository;
    }

    public WeightRepository weightRepository() {
        return weightRepository;
    }

    public DietRepository dietRepository() {
        return dietRepository;
    }

    public ExerciseRepository exerciseRepository() {
        return exerciseRepository;
    }

    public NutritionRepository nutritionRepository() {
        return nutritionRepository;
    }

    public ChatRepository chatRepository() {
        return chatRepository;
    }

    public FoodPreferenceRepository foodPreferenceRepository() {
        return foodPreferenceRepository;
    }

    public AiRecordRepository aiRecordRepository() {
        return aiRecordRepository;
    }

    public LocalDataAdminRepository localDataAdminRepository() {
        return localDataAdminRepository;
    }

    public ChatImageStore chatImageStore() {
        return chatImageStore;
    }

    public DeepSeekBalanceRepository deepSeekBalanceRepository() {
        return deepSeekBalanceRepository;
    }

    public ApiKeyStore apiKeyStore() {
        return apiKeyStore;
    }

    public AiModelPreferences aiModelPreferences() {
        return aiModelPreferences;
    }

    public AiModelRegistry aiModelRegistry() {
        return aiModelRegistry;
    }

    public AiToolExecutor aiToolExecutor() {
        return aiToolExecutor;
    }
}
