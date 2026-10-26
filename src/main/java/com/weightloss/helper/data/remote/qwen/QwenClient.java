package com.weightloss.helper.data.remote.qwen;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Shared DashScope-compatible Retrofit client for Qwen-VL.
 */
public final class QwenClient {

    private static volatile QwenVisionApi api;

    private QwenClient() {
    }

    public static QwenVisionApi getApi() {
        QwenVisionApi local = api;
        if (local == null) {
            synchronized (QwenClient.class) {
                local = api;
                if (local == null) {
                    OkHttpClient client = new OkHttpClient.Builder()
                            .connectTimeout(30, TimeUnit.SECONDS)
                            .readTimeout(90, TimeUnit.SECONDS)
                            .callTimeout(120, TimeUnit.SECONDS)
                            .build();
                    Retrofit retrofit = new Retrofit.Builder()
                            .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1/")
                            .client(client)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();
                    local = retrofit.create(QwenVisionApi.class);
                    api = local;
                }
            }
        }
        return local;
    }
}
