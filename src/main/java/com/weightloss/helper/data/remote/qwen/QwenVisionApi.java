package com.weightloss.helper.data.remote.qwen;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

/**
 * DashScope's OpenAI-compatible multimodal chat endpoint.
 */
public interface QwenVisionApi {

    @POST("chat/completions")
    Call<QwenVisionResponse> analyze(
            @Header("Authorization") String authorization,
            @Body QwenVisionRequest request);
}
