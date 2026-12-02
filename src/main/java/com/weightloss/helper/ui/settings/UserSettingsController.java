package com.weightloss.helper.ui.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.weightloss.helper.R;
import com.weightloss.helper.app.AppContainer;
import com.weightloss.helper.data.local.ApiKeyStore;
import com.weightloss.helper.data.repository.DeepSeekBalanceRepository;
import com.weightloss.helper.domain.repository.LocalDataAdminRepository;

/**
 * Owns API key settings, balance display, about information, and data reset.
 */
public final class UserSettingsController {

    private final Activity activity;
    private final ApiKeyStore apiKeyStore;
    private final DeepSeekBalanceRepository balanceRepository;
    private final LocalDataAdminRepository localDataAdminRepository;
    private final TextView balanceValue;
    private final TextView balanceHint;
    private final Runnable onDataCleared;

    public UserSettingsController(
            Activity activity,
            AppContainer container,
            View userScreen,
            Runnable onDataCleared) {
        this.activity = activity;
        apiKeyStore = container.apiKeyStore();
        balanceRepository = container.deepSeekBalanceRepository();
        localDataAdminRepository = container.localDataAdminRepository();
        this.onDataCleared = onDataCleared;
        balanceValue = userScreen.findViewById(R.id.user_balance_value);
        balanceHint = userScreen.findViewById(R.id.user_balance_hint);

        userScreen.findViewById(R.id.user_api_keys)
                .setOnClickListener(view -> showApiKeysDialog());
        userScreen.findViewById(R.id.user_about)
                .setOnClickListener(view -> showAboutDialog());
        userScreen.findViewById(R.id.user_clear_data)
                .setOnClickListener(view -> confirmClearData());
    }

    public void refreshBalance() {
        String apiKey = apiKeyStore.getDeepSeekKey().trim();
        if (apiKey.isEmpty()) {
            balanceValue.setText(R.string.user_balance_value);
            balanceHint.setText(R.string.user_balance_missing_key);
            return;
        }

        balanceValue.setText(R.string.user_balance_loading);
        balanceHint.setText(R.string.user_balance_hint);
        balanceRepository.load(apiKey, new DeepSeekBalanceRepository.BalanceCallback() {
            @Override
            public void onSuccess(String amount, String currency) {
                activity.runOnUiThread(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                    String symbol = "CNY".equalsIgnoreCase(currency)
                            ? "¥"
                            : (currency == null || currency.isEmpty()
                            ? ""
                            : currency + " ");
                    balanceValue.setText(activity.getString(
                            R.string.user_balance_amount,
                            symbol,
                            amount));
                    balanceHint.setText(R.string.user_balance_hint);
                });
            }

            @Override
            public void onFailure(int statusCode) {
                activity.runOnUiThread(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                    balanceValue.setText(R.string.user_balance_value);
                    if (statusCode == 401 || statusCode == 403) {
                        balanceHint.setText(R.string.user_balance_invalid);
                    } else if (statusCode
                            == DeepSeekBalanceRepository.BalanceCallback.NETWORK_ERROR) {
                        balanceHint.setText(R.string.user_balance_network_error);
                    } else {
                        balanceHint.setText(R.string.user_balance_failed);
                    }
                });
            }
        });
    }

    public void cancel() {
        balanceRepository.cancel();
    }

    private void showApiKeysDialog() {
        View content = LayoutInflater.from(activity)
                .inflate(R.layout.dialog_api_keys, null, false);
        EditText deepSeekInput = content.findViewById(R.id.input_deepseek_key);
        EditText qwenInput = content.findViewById(R.id.input_qwen_key);
        deepSeekInput.setText(apiKeyStore.getDeepSeekKey());
        qwenInput.setText(apiKeyStore.getQwenKey());

        new AlertDialog.Builder(activity)
                .setTitle(R.string.api_dialog_title)
                .setView(content)
                .setNegativeButton(R.string.api_cancel, null)
                .setPositiveButton(R.string.api_save, (dialog, which) -> {
                    apiKeyStore.save(
                            deepSeekInput.getText().toString().trim(),
                            qwenInput.getText().toString().trim());
                    Toast.makeText(
                            activity,
                            R.string.api_saved,
                            Toast.LENGTH_SHORT).show();
                    refreshBalance();
                })
                .show();
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(activity)
                .setTitle(R.string.about_title)
                .setMessage(R.string.about_message)
                .setPositiveButton(R.string.about_close, null)
                .show();
    }

    private void confirmClearData() {
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(R.string.user_clear_data_confirm_title)
                .setMessage(R.string.user_clear_data_confirm_message)
                .setNegativeButton(R.string.user_clear_data_cancel, null)
                .setPositiveButton(
                        R.string.user_clear_data_confirm,
                        (ignored, which) -> clearData())
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(
                AlertDialog.BUTTON_POSITIVE).setTextColor(
                activity.getColor(R.color.danger)));
        dialog.show();
    }

    private void clearData() {
        AlertDialog progress = new AlertDialog.Builder(activity)
                .setTitle(R.string.user_clear_data_progress_title)
                .setMessage(R.string.user_clear_data_progress_message)
                .setCancelable(false)
                .create();
        progress.show();

        localDataAdminRepository.clearAllData((ignored, error) -> activity.runOnUiThread(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            progress.dismiss();
            if (error != null) {
                Toast.makeText(
                        activity,
                        R.string.user_clear_data_failed,
                        Toast.LENGTH_LONG).show();
                return;
            }
            onDataCleared.run();
        }));
    }
}
