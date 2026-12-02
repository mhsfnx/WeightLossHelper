package com.weightloss.helper.data.repository;

import com.weightloss.helper.data.remote.deepseek.DeepSeekApi;
import com.weightloss.helper.data.remote.deepseek.DeepSeekChatRequest;
import com.weightloss.helper.data.remote.deepseek.DeepSeekChatResult;
import com.weightloss.helper.data.remote.deepseek.DeepSeekChatResponse;
import com.weightloss.helper.data.remote.deepseek.DeepSeekClient;
import com.weightloss.helper.domain.model.ChatMessage;
import com.weightloss.helper.domain.model.DailyDietContext;
import com.weightloss.helper.domain.model.AiTimeContext;
import com.weightloss.helper.domain.model.RecordReference;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Coordinates DeepSeek chat requests and limits the context sent to the model.
 */
public final class DeepSeekChatRepository {

    private static final int MAX_CONTEXT_MESSAGES = 20;

    private final DeepSeekApi api;
    private Call<DeepSeekChatResponse> activeCall;

    public DeepSeekChatRepository() {
        api = DeepSeekClient.getApi();
    }

    public void send(
            String apiKey,
            List<ChatMessage> conversation,
            List<String> favoriteFoods,
            List<RecordReference> recentRecords,
            DailyDietContext dailyDietContext,
            AiTimeContext timeContext,
            ResultCallback callback) {
        cancel();

        int start = Math.max(0, conversation.size() - MAX_CONTEXT_MESSAGES);
        List<ChatMessage> context = new ArrayList<>(conversation.subList(start, conversation.size()));
        DeepSeekChatRequest request =
                new DeepSeekChatRequest(
                        context,
                        favoriteFoods,
                        recentRecords,
                        dailyDietContext,
                        timeContext);

        Call<DeepSeekChatResponse> call =
                api.createChatCompletion("Bearer " + apiKey, request);
        activeCall = call;
        call.enqueue(new Callback<DeepSeekChatResponse>() {
            @Override
            public void onResponse(Call<DeepSeekChatResponse> ignored,
                                   Response<DeepSeekChatResponse> response) {
                if (activeCall == call) {
                    activeCall = null;
                }
                if (!response.isSuccessful()) {
                    callback.onFailure(response.code());
                    return;
                }

                DeepSeekChatResponse body = response.body();
                DeepSeekChatResult result = body == null
                        ? new DeepSeekChatResult("", null)
                        : body.toResult();
                if (result.getContent().isEmpty() && !result.hasToolCalls()) {
                    callback.onFailure(ResultCallback.EMPTY_RESPONSE);
                    return;
                }
                callback.onSuccess(result);
            }

            @Override
            public void onFailure(Call<DeepSeekChatResponse> ignored, Throwable throwable) {
                if (activeCall == call) {
                    activeCall = null;
                }
                callback.onFailure(throwable instanceof IOException
                        ? ResultCallback.NETWORK_ERROR
                        : ResultCallback.UNKNOWN_ERROR);
            }
        });
    }

    public void cancel() {
        if (activeCall != null && !activeCall.isExecuted()) {
            activeCall.cancel();
        }
        activeCall = null;
    }

    public interface ResultCallback {
        int NETWORK_ERROR = 0;
        int EMPTY_RESPONSE = -1;
        int UNKNOWN_ERROR = -2;

        void onSuccess(DeepSeekChatResult result);

        void onFailure(int statusCode);
    }
}
