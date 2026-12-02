package com.weightloss.helper.domain.ai;

import android.net.Uri;

import java.util.List;

/**
 * Vision-model provider contract.
 */
public interface VisionAiService {

    String getProviderId();

    void analyze(
            String apiKey,
            List<Uri> imageUris,
            String userText,
            Callback callback);

    void cancel();

    interface Callback {
        void onSuccess(String analysis);

        void onFailure(int statusCode, String detail);
    }
}
