package com.weightloss.helper.data.repository;

import com.weightloss.helper.data.remote.deepseek.DeepSeekBalanceResponse;
import com.weightloss.helper.data.remote.deepseek.DeepSeekClient;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Reads the DeepSeek account balance requested by the user's own API key.
 */
public final class DeepSeekBalanceRepository {

    private Call<DeepSeekBalanceResponse> activeCall;

    public void load(String apiKey, BalanceCallback callback) {
        cancel();
        Call<DeepSeekBalanceResponse> call = DeepSeekClient.getApi()
                .getBalance("Bearer " + apiKey);
        activeCall = call;
        call.enqueue(new Callback<DeepSeekBalanceResponse>() {
            @Override
            public void onResponse(Call<DeepSeekBalanceResponse> ignored,
                                   Response<DeepSeekBalanceResponse> response) {
                if (activeCall == call) {
                    activeCall = null;
                }
                if (!response.isSuccessful()) {
                    callback.onFailure(response.code());
                    return;
                }
                DeepSeekBalanceResponse body = response.body();
                DeepSeekBalanceResponse.BalanceInfo balance =
                        body == null ? null : body.preferredBalance();
                if (balance == null || balance.getTotalBalance().isEmpty()) {
                    callback.onFailure(BalanceCallback.EMPTY_BALANCE);
                    return;
                }
                callback.onSuccess(balance.getTotalBalance(), balance.getCurrency());
            }

            @Override
            public void onFailure(Call<DeepSeekBalanceResponse> ignored, Throwable throwable) {
                if (activeCall == call) {
                    activeCall = null;
                }
                callback.onFailure(throwable instanceof IOException
                        ? BalanceCallback.NETWORK_ERROR
                        : BalanceCallback.UNKNOWN_ERROR);
            }
        });
    }

    public void cancel() {
        if (activeCall != null && !activeCall.isExecuted()) {
            activeCall.cancel();
        }
        activeCall = null;
    }

    public interface BalanceCallback {
        int NETWORK_ERROR = 0;
        int EMPTY_BALANCE = -1;
        int UNKNOWN_ERROR = -2;

        void onSuccess(String amount, String currency);

        void onFailure(int statusCode);
    }
}
