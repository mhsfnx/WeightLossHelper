package com.weightloss.helper.data.remote.deepseek;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

/**
 * DeepSeek's OpenAI-compatible chat-completions endpoint.
 */
public interface DeepSeekApi {

    @POST("chat/completions")
    Call<DeepSeekChatResponse> createChatCompletion(
            @Header("Authorization") String authorization,
            @Body DeepSeekChatRequest request);

    @GET("user/balance")
    Call<DeepSeekBalanceResponse> getBalance(
            @Header("Authorization") String authorization);
}
