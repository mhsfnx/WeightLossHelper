package com.weightloss.helper.domain.ai;

/**
 * Text-model provider contract.
 */
public interface TextAiService {

    String getProviderId();

    void complete(String apiKey, AiChatRequest request, Callback callback);

    void cancel();

    interface Callback {
        void onSuccess(AiChatResponse response);

        void onFailure(int statusCode);
    }
}
