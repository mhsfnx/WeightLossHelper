package com.weightloss.helper.data.remote.ai;

import android.net.Uri;

import com.weightloss.helper.data.repository.QwenVisionRepository;
import com.weightloss.helper.domain.ai.AiErrorCode;
import com.weightloss.helper.domain.ai.AiProviderIds;
import com.weightloss.helper.domain.ai.VisionAiService;

import java.util.List;

/**
 * Adapts Qwen-VL to the provider-neutral vision contract.
 */
public final class QwenVisionAiService implements VisionAiService {

    private final QwenVisionRepository repository;

    public QwenVisionAiService(QwenVisionRepository repository) {
        this.repository = repository;
    }

    @Override
    public String getProviderId() {
        return AiProviderIds.QWEN_VL;
    }

    @Override
    public void analyze(
            String apiKey,
            List<Uri> imageUris,
            String userText,
            Callback callback) {
        repository.analyze(
                apiKey,
                imageUris,
                userText,
                new QwenVisionRepository.VisionCallback() {
                    @Override
                    public void onSuccess(String analysis) {
                        callback.onSuccess(analysis);
                    }

                    @Override
                    public void onFailure(int statusCode, String detail) {
                        callback.onFailure(toCommonError(statusCode), detail);
                    }
                });
    }

    @Override
    public void cancel() {
        repository.cancel();
    }

    private int toCommonError(int statusCode) {
        if (statusCode == QwenVisionRepository.VisionCallback.NETWORK_ERROR) {
            return AiErrorCode.NETWORK_ERROR;
        }
        if (statusCode == QwenVisionRepository.VisionCallback.EMPTY_RESULT) {
            return AiErrorCode.EMPTY_RESPONSE;
        }
        if (statusCode == QwenVisionRepository.VisionCallback.UNKNOWN_ERROR) {
            return AiErrorCode.UNKNOWN_ERROR;
        }
        if (statusCode == QwenVisionRepository.VisionCallback.IMAGE_ERROR) {
            return AiErrorCode.IMAGE_ERROR;
        }
        return statusCode;
    }
}
