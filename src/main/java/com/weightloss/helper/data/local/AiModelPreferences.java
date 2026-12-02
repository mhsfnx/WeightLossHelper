package com.weightloss.helper.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import com.weightloss.helper.domain.ai.AiProviderIds;

/**
 * Stores the currently selected text and vision providers.
 */
public final class AiModelPreferences {

    private static final String PREFS_NAME = "ai_model_selection";
    private static final String KEY_TEXT_PROVIDER = "text_provider";
    private static final String KEY_VISION_PROVIDER = "vision_provider";

    private final SharedPreferences preferences;

    public AiModelPreferences(Context context) {
        preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getTextProviderId() {
        return preferences.getString(KEY_TEXT_PROVIDER, AiProviderIds.DEEPSEEK);
    }

    public String getVisionProviderId() {
        return preferences.getString(KEY_VISION_PROVIDER, AiProviderIds.QWEN_VL);
    }

    public void setTextProviderId(String providerId) {
        preferences.edit().putString(KEY_TEXT_PROVIDER, providerId).apply();
    }

    public void setVisionProviderId(String providerId) {
        preferences.edit().putString(KEY_VISION_PROVIDER, providerId).apply();
    }

    public void clearAll() {
        preferences.edit().clear().apply();
    }
}
