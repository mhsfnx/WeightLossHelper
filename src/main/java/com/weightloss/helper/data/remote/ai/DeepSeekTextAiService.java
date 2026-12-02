package com.weightloss.helper.data.remote.ai;

import com.weightloss.helper.data.remote.deepseek.DeepSeekChatResult;
import com.weightloss.helper.data.remote.deepseek.DeepSeekToolCall;
import com.weightloss.helper.data.repository.DeepSeekChatRepository;
import com.weightloss.helper.domain.ai.AiChatRequest;
import com.weightloss.helper.domain.ai.AiChatResponse;
import com.weightloss.helper.domain.ai.AiErrorCode;
import com.weightloss.helper.domain.ai.AiProviderIds;
import com.weightloss.helper.domain.ai.AiToolInvocation;
import com.weightloss.helper.domain.ai.TextAiService;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapts DeepSeek's transport model to the provider-neutral text contract.
 */
public final class DeepSeekTextAiService implements TextAiService {

    private final DeepSeekChatRepository repository;

    public DeepSeekTextAiService(DeepSeekChatRepository repository) {
        this.repository = repository;
    }

    @Override
    public String getProviderId() {
        return AiProviderIds.DEEPSEEK;
    }

    @Override
    public void complete(String apiKey, AiChatRequest request, Callback callback) {
        repository.send(
                apiKey,
                request.getConversation(),
                request.getFavoriteFoods(),
                request.getRecentRecords(),
                request.getDailyDietContext(),
                request.getTimeContext(),
                new DeepSeekChatRepository.ResultCallback() {
                    @Override
                    public void onSuccess(DeepSeekChatResult result) {
                        List<AiToolInvocation> invocations = new ArrayList<>();
                        for (DeepSeekToolCall call : result.getToolCalls()) {
                            if (call.getFunction() != null) {
                                invocations.add(new AiToolInvocation(
                                        call.getId(),
                                        call.getFunction().getName(),
                                        call.getFunction().getArguments()));
                            }
                        }
                        callback.onSuccess(new AiChatResponse(
                                result.getContent(), invocations));
                    }

                    @Override
                    public void onFailure(int statusCode) {
                        callback.onFailure(toCommonError(statusCode));
                    }
                });
    }

    @Override
    public void cancel() {
        repository.cancel();
    }

    private int toCommonError(int statusCode) {
        if (statusCode == DeepSeekChatRepository.ResultCallback.NETWORK_ERROR) {
            return AiErrorCode.NETWORK_ERROR;
        }
        if (statusCode == DeepSeekChatRepository.ResultCallback.EMPTY_RESPONSE) {
            return AiErrorCode.EMPTY_RESPONSE;
        }
        if (statusCode == DeepSeekChatRepository.ResultCallback.UNKNOWN_ERROR) {
            return AiErrorCode.UNKNOWN_ERROR;
        }
        return statusCode;
    }
}
