package com.weightloss.helper.data.remote.deepseek;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * DeepSeek account balance response.
 */
public final class DeepSeekBalanceResponse {

    @SerializedName("is_available")
    private boolean isAvailable;

    @SerializedName("balance_infos")
    private List<BalanceInfo> balanceInfos;

    public boolean isAvailable() {
        return isAvailable;
    }

    public BalanceInfo preferredBalance() {
        if (balanceInfos == null || balanceInfos.isEmpty()) {
            return null;
        }
        for (BalanceInfo info : balanceInfos) {
            if ("CNY".equalsIgnoreCase(info.currency)) {
                return info;
            }
        }
        return balanceInfos.get(0);
    }

    public static final class BalanceInfo {
        private String currency;

        @SerializedName("total_balance")
        private String totalBalance;

        public String getCurrency() {
            return currency == null ? "" : currency;
        }

        public String getTotalBalance() {
            return totalBalance == null ? "" : totalBalance;
        }
    }
}
