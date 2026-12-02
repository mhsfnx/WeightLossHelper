package com.weightloss.helper;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import com.weightloss.helper.app.AppContainer;
import com.weightloss.helper.ui.chat.ChatController;
import com.weightloss.helper.ui.record.RecordScreenController;
import com.weightloss.helper.ui.settings.UserSettingsController;

/**
 * Activity-level composition root for navigation, chat, record, and user screens.
 */
public final class MainActivity extends Activity {

    private static final String STATE_SCREEN = "active_screen";
    private static final int SCREEN_CHAT = 0;
    private static final int SCREEN_RECORD = 1;
    private static final int SCREEN_USER = 2;

    private View chatScreen;
    private View recordScreen;
    private View userScreen;
    private TextView navChat;
    private TextView navRecord;
    private TextView navUser;

    private AppContainer appContainer;
    private ChatController chatController;
    private RecordScreenController recordController;
    private UserSettingsController userSettingsController;
    private int activeScreen = SCREEN_CHAT;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        appContainer = new AppContainer(this);

        recordController = new RecordScreenController(
                this,
                appContainer.profileRepository(),
                appContainer.weightRepository(),
                appContainer.dietRepository(),
                appContainer.exerciseRepository(),
                appContainer.nutritionRepository(),
                recordScreen);
        chatController = new ChatController(
                this,
                appContainer,
                findViewById(R.id.root),
                recordController::refresh);
        chatController.initialize();
        userSettingsController = new UserSettingsController(
                this,
                appContainer,
                userScreen,
                this::restartAfterDataClear);

        setupNavigation();
        int initialScreen = savedInstanceState == null
                ? SCREEN_CHAT
                : savedInstanceState.getInt(STATE_SCREEN, SCREEN_CHAT);
        showScreen(initialScreen);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putInt(STATE_SCREEN, activeScreen);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        if (chatController != null) {
            chatController.cancel();
        }
        if (userSettingsController != null) {
            userSettingsController.cancel();
        }
        super.onDestroy();
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (chatController != null) {
            chatController.onRequestPermissionsResult(requestCode, grantResults);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (chatController != null) {
            chatController.onActivityResult(requestCode, resultCode, data);
        }
    }

    private void bindViews() {
        chatScreen = findViewById(R.id.screen_chat);
        recordScreen = findViewById(R.id.screen_record);
        userScreen = findViewById(R.id.screen_user);
        navChat = findViewById(R.id.nav_ai);
        navRecord = findViewById(R.id.nav_record);
        navUser = findViewById(R.id.nav_user);
    }

    private void setupNavigation() {
        navChat.setOnClickListener(view -> showScreen(SCREEN_CHAT));
        navRecord.setOnClickListener(view -> showScreen(SCREEN_RECORD));
        navUser.setOnClickListener(view -> showScreen(SCREEN_USER));
    }

    private void showScreen(int screen) {
        activeScreen = screen;
        chatScreen.setVisibility(screen == SCREEN_CHAT ? View.VISIBLE : View.GONE);
        recordScreen.setVisibility(screen == SCREEN_RECORD ? View.VISIBLE : View.GONE);
        userScreen.setVisibility(screen == SCREEN_USER ? View.VISIBLE : View.GONE);

        styleNavItem(navChat, screen == SCREEN_CHAT);
        styleNavItem(navRecord, screen == SCREEN_RECORD);
        styleNavItem(navUser, screen == SCREEN_USER);

        if (screen != SCREEN_CHAT) {
            hideKeyboard();
        }
        if (screen == SCREEN_RECORD) {
            recordController.refresh();
        } else if (screen == SCREEN_USER) {
            userSettingsController.refreshBalance();
        }
    }

    private void styleNavItem(TextView item, boolean selected) {
        if (item == navChat) {
            item.setBackgroundResource(selected
                    ? R.drawable.bg_nav_ai_ring_active
                    : R.drawable.bg_nav_ai_ring);
            item.setTextColor(getColor(R.color.accent));
            return;
        }
        item.setBackgroundResource(selected
                ? R.drawable.bg_nav_active
                : android.R.color.transparent);
        item.setTextColor(getColor(selected ? R.color.accent : R.color.text_secondary));
    }

    private void hideKeyboard() {
        View focus = getCurrentFocus();
        if (focus == null) {
            return;
        }
        InputMethodManager manager =
                (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (manager != null) {
            manager.hideSoftInputFromWindow(focus.getWindowToken(), 0);
        }
    }

    private void restartAfterDataClear() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
