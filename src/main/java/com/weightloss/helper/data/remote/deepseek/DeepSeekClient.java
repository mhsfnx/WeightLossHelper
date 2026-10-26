package com.weightloss.helper.data.remote.deepseek;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Shared Retrofit client for DeepSeek requests.
 */
public final class DeepSeekClient {

    private static volatile DeepSeekApi api;

    private DeepSeekClient() {
    }

    public static DeepSeekApi getApi() {
        DeepSeekApi local = api;
        if (local == null) {
            synchronized (DeepSeekClient.class) {
                local = api;
                if (local == null) {
                    OkHttpClient httpClient = new OkHttpClient.Builder()
                            .connectTimeout(20, TimeUnit.SECONDS)
                            .readTimeout(60, TimeUnit.SECONDS)
                            .callTimeout(75, TimeUnit.SECONDS)
                            .build();

                    Retrofit retrofit = new Retrofit.Builder()
                            .baseUrl("https://api.deepseek.com/")
                            .client(httpClient)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();

                    local = retrofit.create(DeepSeekApi.class);
                    api = local;
                }
            }
        }
        return local;
    }
}
