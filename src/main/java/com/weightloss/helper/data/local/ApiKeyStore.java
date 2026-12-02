package com.weightloss.helper.data.local;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Stores the user's API keys in app-private preferences.
 *
 * Encryption can be added before release; keys must never be logged.
 */
public final class ApiKeyStore {

    private static final String PREFS_NAME = "api_keys";
    private static final String KEY_DEEPSEEK = "deepseek";
    private static final String KEY_QWEN = "qwen";
    private static final String PROVIDER_KEY_PREFIX = "provider_";

    private final SharedPreferences preferences;

    public ApiKeyStore(Context context) {
        preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getDeepSeekKey() {
        return preferences.getString(KEY_DEEPSEEK, "");
    }

    public String getQwenKey() {
        return preferences.getString(KEY_QWEN, "");
    }

    public void save(String deepSeekKey, String qwenKey) {
        preferences.edit()
                .putString(KEY_DEEPSEEK, deepSeekKey)
                .putString(KEY_QWEN, qwenKey)
                .apply();
    }

    public String getKeyForProvider(String providerId) {
        if ("deepseek".equals(providerId)) {
            return getDeepSeekKey();
        }
        if ("qwen-vl".equals(providerId)) {
            return getQwenKey();
        }
        return preferences.getString(PROVIDER_KEY_PREFIX + providerId, "");
    }

    public void saveKeyForProvider(String providerId, String apiKey) {
        if ("deepseek".equals(providerId)) {
            preferences.edit().putString(KEY_DEEPSEEK, apiKey).apply();
        } else if ("qwen-vl".equals(providerId)) {
            preferences.edit().putString(KEY_QWEN, apiKey).apply();
        } else {
            preferences.edit()
                    .putString(PROVIDER_KEY_PREFIX + providerId, apiKey)
                    .apply();
        }
    }

    public void clearAll() {
        preferences.edit().clear().apply();
    }
}
