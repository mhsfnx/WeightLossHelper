package com.weightloss.helper;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.weightloss.helper.data.local.ApiKeyStore;
import com.weightloss.helper.data.remote.deepseek.DeepSeekChatResult;
import com.weightloss.helper.data.remote.deepseek.DeepSeekToolCall;
import com.weightloss.helper.data.repository.DeepSeekBalanceRepository;
import com.weightloss.helper.data.repository.DeepSeekChatRepository;
import com.weightloss.helper.data.repository.LocalDataRepository;
import com.weightloss.helper.data.repository.QwenVisionRepository;
import com.weightloss.helper.domain.model.ChatMessage;
import com.weightloss.helper.domain.model.ProfileUpdate;
import com.weightloss.helper.domain.model.RecordDraft;
import com.weightloss.helper.domain.model.RecordReference;
import com.weightloss.helper.domain.model.RecordUpdate;
import com.weightloss.helper.domain.usecase.AiToolCallInterpreter;
import com.weightloss.helper.ui.record.RecordScreenController;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Hosts the three primary app screens and their lightweight interactions.
 */
public final class MainActivity extends Activity {

    private static final String STATE_SCREEN = "active_screen";
    private static final int REQUEST_CAMERA_PERMISSION = 1001;
    private static final int REQUEST_TAKE_PHOTO = 1002;
    private static final int REQUEST_PICK_IMAGE = 1003;
    private static final int MAX_SESSION_MESSAGES = 40;
    private static final int SCREEN_CHAT = 0;
    private static final int SCREEN_RECORD = 1;
    private static final int SCREEN_USER = 2;

    private View chatScreen;
    private View recordScreen;
    private View userScreen;
    private TextView navChat;
    private TextView navRecord;
    private TextView navUser;
    private ScrollView chatScroll;
    private LinearLayout chatMessages;
    private EditText chatInput;
    private ImageButton chatSend;
    private View attachmentPanel;
    private LinearLayout pendingImagesContainer;
    private TextView pendingImagesLabel;
    private DeepSeekChatRepository chatRepository;
    private DeepSeekBalanceRepository balanceRepository;
    private QwenVisionRepository qwenVisionRepository;
    private LocalDataRepository localDataRepository;
    private RecordScreenController recordController;
    private final AiToolCallInterpreter toolCallInterpreter = new AiToolCallInterpreter();
    private final List<ChatMessage> conversation = new ArrayList<>();
    private final List<String> favoriteFoods = new ArrayList<>();
    private final List<RecordReference> recentRecords = new ArrayList<>();
    private TextView balanceValue;
    private TextView balanceHint;
    private boolean historyReady;
    private boolean isSending;
    private int activeScreen = SCREEN_CHAT;
    private File pendingCameraFile;
    private Uri pendingCameraUri;
    private final List<File> pendingCameraFiles = new ArrayList<>();
    private final List<PendingImage> pendingImageItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        chatRepository = new DeepSeekChatRepository();
        balanceRepository = new DeepSeekBalanceRepository();
        qwenVisionRepository = new QwenVisionRepository(this);
        localDataRepository = new LocalDataRepository(this);
        recordController = new RecordScreenController(this, localDataRepository, recordScreen);
        setupNavigation();
        setupChat();
        loadChatHistory();
        loadFoodPreferences();
        setupUser();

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
        if (chatRepository != null) {
            chatRepository.cancel();
        }
        if (balanceRepository != null) {
            balanceRepository.cancel();
        }
        if (qwenVisionRepository != null) {
            qwenVisionRepository.cancel();
        }
        super.onDestroy();
    }

    private void bindViews() {
        chatScreen = findViewById(R.id.screen_chat);
        recordScreen = findViewById(R.id.screen_record);
        userScreen = findViewById(R.id.screen_user);

        navChat = findViewById(R.id.nav_ai);
        navRecord = findViewById(R.id.nav_record);
        navUser = findViewById(R.id.nav_user);

        chatScroll = findViewById(R.id.chat_scroll);
        chatMessages = findViewById(R.id.chat_messages);
        chatInput = findViewById(R.id.chat_input);
        attachmentPanel = findViewById(R.id.chat_attachment_panel);
        pendingImagesContainer = findViewById(R.id.chat_pending_images);
        pendingImagesLabel = findViewById(R.id.chat_pending_label);
        balanceValue = findViewById(R.id.user_balance_value);
        balanceHint = findViewById(R.id.user_balance_hint);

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
        }
        if (screen == SCREEN_USER) {
            refreshBalance();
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

    private void setupChat() {
        ImageButton camera = findViewById(R.id.chat_camera);
        chatSend = findViewById(R.id.chat_send);

        camera.setOnClickListener(view -> showImageSourceDialog());
        findViewById(R.id.chat_add_more_photo)
                .setOnClickListener(view -> showImageSourceDialog());
        findViewById(R.id.chat_cancel_attachments)
                .setOnClickListener(view -> clearPendingImages(true));
        chatSend.setOnClickListener(view -> submitChatMessage());
        chatInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                submitChatMessage();
                return true;
            }
            return false;
        });
    }

    private void showImageSourceDialog() {
        if (isSending) {
            Toast.makeText(this, R.string.chat_wait_for_reply, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!historyReady) {
            Toast.makeText(this, R.string.chat_history_loading, Toast.LENGTH_SHORT).show();
            return;
        }
        if (pendingImageItems.size() >= 4) {
            Toast.makeText(this, R.string.chat_max_images, Toast.LENGTH_SHORT).show();
            return;
        }
        String[] options = {
                getString(R.string.chat_take_photo),
                getString(R.string.chat_choose_gallery)
        };
        new AlertDialog.Builder(this)
                .setTitle(R.string.chat_add_image_title)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        openCamera();
                    } else {
                        openGallery();
                    }
                })
                .setNegativeButton(R.string.api_cancel, null)
                .show();
    }

    private void openCamera() {
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION);
            return;
        }

        File directory = new File(getFilesDir(), "chat_images");
        if (!directory.exists() && !directory.mkdirs()) {
            Toast.makeText(this, R.string.chat_image_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            pendingCameraFile = File.createTempFile("camera_", ".jpg", directory);
            pendingCameraUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    pendingCameraFile);
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, pendingCameraUri);
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(intent, REQUEST_TAKE_PHOTO);
        } catch (IOException | ActivityNotFoundException error) {
            deletePendingCameraFile();
            Toast.makeText(this, R.string.chat_camera_unavailable, Toast.LENGTH_SHORT).show();
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, REQUEST_PICK_IMAGE);
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(
                        this,
                        R.string.chat_camera_permission_denied,
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_TAKE_PHOTO) {
            Uri capturedUri = pendingCameraUri;
            File capturedFile = pendingCameraFile;
            pendingCameraUri = null;
            pendingCameraFile = null;
            if (resultCode == RESULT_OK && capturedUri != null) {
                if (queueSelectedImage(capturedUri)) {
                    if (capturedFile != null) {
                        pendingCameraFiles.add(capturedFile);
                    }
                } else if (capturedFile != null) {
                    deleteFile(capturedFile);
                }
            } else {
                deleteFile(capturedFile);
            }
            return;
        }

        if (requestCode == REQUEST_PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            Uri selectedUri = data.getData();
            if (selectedUri == null) {
                return;
            }
            if ((data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0) {
                try {
                    getContentResolver().takePersistableUriPermission(
                            selectedUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (SecurityException ignored) {
                    // The current runtime grant is enough for this session.
                }
            }
            queueSelectedImage(selectedUri);
        }
    }

    private void deletePendingCameraFile() {
        deleteFile(pendingCameraFile);
        pendingCameraFile = null;
    }

    private void deleteFile(File file) {
        if (file != null && file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    private boolean queueSelectedImage(Uri imageUri) {
        if (pendingImageItems.size() >= 4) {
            Toast.makeText(this, R.string.chat_max_images, Toast.LENGTH_SHORT).show();
            return false;
        }

        Bitmap bitmap = decodeSampledBitmap(imageUri, dp(180));
        if (bitmap == null) {
            Toast.makeText(this, R.string.chat_image_failed, Toast.LENGTH_SHORT).show();
            return false;
        }

        PendingImage item = new PendingImage(imageUri, bitmap);
        pendingImageItems.add(item);

        ImageView thumbnail = new ImageView(this);
        thumbnail.setImageBitmap(bitmap);
        thumbnail.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbnail.setBackgroundResource(R.drawable.bg_chat_image);
        thumbnail.setClipToOutline(true);
        thumbnail.setContentDescription(getString(R.string.chat_image_content_description));
        LinearLayout.LayoutParams thumbnailParams =
                new LinearLayout.LayoutParams(dp(64), dp(64));
        thumbnailParams.setMargins(0, 0, dp(8), 0);
        pendingImagesContainer.addView(thumbnail, thumbnailParams);

        attachmentPanel.setVisibility(View.VISIBLE);
        pendingImagesLabel.setText(getString(
                R.string.chat_pending_images, pendingImageItems.size()));
        return true;
    }

    private void clearPendingImages(boolean deleteCameraFiles) {
        pendingImageItems.clear();
        pendingImagesContainer.removeAllViews();
        pendingImagesLabel.setText("");
        attachmentPanel.setVisibility(View.GONE);
        if (deleteCameraFiles) {
            for (File file : pendingCameraFiles) {
                deleteFile(file);
            }
        }
        pendingCameraFiles.clear();
    }

    private void addImageMessage(Bitmap bitmap) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.END);

        ImageView image = new ImageView(this);
        image.setImageBitmap(bitmap);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackgroundResource(R.drawable.bg_chat_image);
        image.setClipToOutline(true);
        image.setContentDescription(getString(R.string.chat_image_content_description));

        row.addView(image, new LinearLayout.LayoutParams(dp(220), dp(220)));
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = dp(10);
        chatMessages.addView(row, rowParams);
        chatScroll.post(() -> chatScroll.fullScroll(View.FOCUS_DOWN));
    }

    private Bitmap decodeSampledBitmap(Uri uri, int requestedSize) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream input = getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(input, null, bounds);
        } catch (IOException | SecurityException error) {
            return null;
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null;
        }

        int sampleSize = 1;
        while (bounds.outWidth / sampleSize > requestedSize * 2
                || bounds.outHeight / sampleSize > requestedSize * 2) {
            sampleSize *= 2;
        }

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sampleSize;
        try (InputStream input = getContentResolver().openInputStream(uri)) {
            return BitmapFactory.decodeStream(input, null, options);
        } catch (IOException | SecurityException error) {
            return null;
        }
    }

    private void submitChatMessage() {
        String message = chatInput.getText().toString().trim();
        boolean hasImages = !pendingImageItems.isEmpty();
        if (message.isEmpty() && !hasImages) {
            Toast.makeText(this, R.string.chat_empty_message, Toast.LENGTH_SHORT).show();
            return;
        }
        if (isSending) {
            Toast.makeText(this, R.string.chat_wait_for_reply, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!historyReady) {
            Toast.makeText(this, R.string.chat_history_loading, Toast.LENGTH_SHORT).show();
            return;
        }

        if (hasImages) {
            sendPendingImageMessage(message);
            return;
        }

        addChatMessage(message, true);
        chatInput.setText("");
        localDataRepository.saveChatMessage(
                new ChatMessage(ChatMessage.ROLE_USER, message),
                error -> {
                    // A storage failure should not prevent the current AI request.
                });

        String apiKey = new ApiKeyStore(this).getDeepSeekKey().trim();
        if (apiKey.isEmpty()) {
            addChatMessage(getString(R.string.chat_missing_key), false);
            return;
        }

        remember(new ChatMessage(ChatMessage.ROLE_USER, message));
        TextView thinkingBubble = addChatMessage(getString(R.string.chat_thinking), false);
        thinkingBubble.setAlpha(0.62f);
        setSending(true);

        loadRecentRecordReferences(
                () -> sendChatRequest(apiKey, thinkingBubble, new ArrayList<>(conversation)));
    }

    private void sendPendingImageMessage(String text) {
        List<PendingImage> images = new ArrayList<>(pendingImageItems);
        List<File> cameraFiles = new ArrayList<>(pendingCameraFiles);
        int imageCount = images.size();
        String userContent = text.isEmpty()
                ? getString(R.string.chat_image_count_message, imageCount)
                : getString(R.string.chat_image_text_message, text, imageCount);

        if (!text.isEmpty()) {
            addChatMessage(text, true);
        }
        for (PendingImage image : images) {
            addImageMessage(image.bitmap);
        }
        chatInput.setText("");

        ChatMessage userMessage = new ChatMessage(ChatMessage.ROLE_USER, userContent);
        remember(userMessage);
        localDataRepository.saveChatMessage(userMessage, error -> {
            // The images and text remain visible if history persistence fails.
        });
        clearPendingImages(false);

        ApiKeyStore keyStore = new ApiKeyStore(this);
        String deepSeekKey = keyStore.getDeepSeekKey().trim();
        if (deepSeekKey.isEmpty()) {
            deleteCameraFiles(cameraFiles);
            addChatMessage(getString(R.string.chat_missing_key), false);
            return;
        }
        String qwenKey = keyStore.getQwenKey().trim();
        if (qwenKey.isEmpty()) {
            deleteCameraFiles(cameraFiles);
            addChatMessage(getString(R.string.chat_qwen_missing_key), false);
            return;
        }

        String description = text.isEmpty()
                ? getString(R.string.chat_no_image_description)
                : text;
        List<Uri> imageUris = new ArrayList<>(imageCount);
        for (PendingImage image : images) {
            imageUris.add(image.uri);
        }

        TextView thinkingBubble = addChatMessage(
                getString(R.string.chat_recognizing_image), false);
        thinkingBubble.setAlpha(0.62f);
        setSending(true);
        qwenVisionRepository.analyze(
                qwenKey,
                imageUris,
                text,
                new QwenVisionRepository.VisionCallback() {
                    @Override
                    public void onSuccess(String analysis) {
                        if (isFinishing() || isDestroyed()) {
                            deleteCameraFiles(cameraFiles);
                            return;
                        }
                        deleteCameraFiles(cameraFiles);
                        thinkingBubble.setText(R.string.chat_thinking);
                        List<ChatMessage> outgoing = new ArrayList<>(conversation);
                        outgoing.set(outgoing.size() - 1, new ChatMessage(
                                ChatMessage.ROLE_USER,
                                getString(
                                        R.string.chat_image_analysis_prompt,
                                        imageCount,
                                        description,
                                        analysis)));
                        loadRecentRecordReferences(
                                () -> sendChatRequest(
                                        deepSeekKey, thinkingBubble, outgoing));
                    }

                    @Override
                    public void onFailure(int statusCode, String detail) {
                        if (isFinishing() || isDestroyed()) {
                            deleteCameraFiles(cameraFiles);
                            return;
                        }
                        deleteCameraFiles(cameraFiles);
                        setSending(false);
                        removeMessageBubble(thinkingBubble);
                        addChatMessage(qwenErrorMessage(statusCode, detail), false);
                    }
                });
    }

    private String qwenErrorMessage(int statusCode, String detail) {
        if (statusCode == 401 || statusCode == 403) {
            return getString(R.string.chat_qwen_key_invalid);
        }
        if (statusCode == 429) {
            return getString(R.string.chat_qwen_rate_limited);
        }
        if (statusCode == QwenVisionRepository.VisionCallback.NETWORK_ERROR) {
            return getString(R.string.chat_qwen_network_error);
        }
        if (statusCode == QwenVisionRepository.VisionCallback.IMAGE_ERROR) {
            return getString(R.string.chat_image_failed);
        }
        if (!detail.isEmpty()) {
            return getString(R.string.chat_qwen_server_error, statusCode, detail);
        }
        return getString(R.string.chat_qwen_analysis_failed);
    }

    private void deleteCameraFiles(List<File> files) {
        for (File file : files) {
            deleteFile(file);
        }
    }

    private void sendChatRequest(
            String apiKey,
            TextView thinkingBubble,
            List<ChatMessage> outgoingConversation) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        chatRepository.send(
                apiKey,
                outgoingConversation,
                new ArrayList<>(favoriteFoods),
                new ArrayList<>(recentRecords),
                new DeepSeekChatRepository.ResultCallback() {
                    @Override
                    public void onSuccess(DeepSeekChatResult result) {
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            if (result.hasToolCalls()) {
                                handleToolCalls(thinkingBubble, result);
                            } else {
                                completeAssistantMessage(
                                        thinkingBubble, result.getContent(), true);
                            }
                        });
                    }

                    @Override
                    public void onFailure(int statusCode) {
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            setSending(false);
                            removeMessageBubble(thinkingBubble);
                            addChatMessage(chatErrorMessage(statusCode), false);
                        });
                    }
                });
    }

    private void handleToolCalls(TextView thinkingBubble, DeepSeekChatResult result) {
        List<RecordDraft> drafts;
        List<RecordUpdate> updates;
        ProfileUpdate profileUpdate;
        try {
            drafts = toolCallInterpreter.interpret(result.getToolCalls());
            updates = toolCallInterpreter.interpretUpdates(result.getToolCalls());
            profileUpdate = toolCallInterpreter.interpretProfileUpdate(result.getToolCalls());
        } catch (RuntimeException error) {
            completeAssistantMessage(
                    thinkingBubble,
                    getString(R.string.chat_record_parse_error),
                    false);
            return;
        }

        if (drafts.isEmpty() && updates.isEmpty() && profileUpdate == null) {
            String fallback = result.getContent().isEmpty()
                    ? getString(R.string.chat_record_parse_error)
                    : result.getContent();
            completeAssistantMessage(thinkingBubble, fallback, !result.getContent().isEmpty());
            return;
        }

        localDataRepository.applyAiOperations(drafts, updates, profileUpdate, (ignored, error) -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            if (error != null) {
                completeAssistantMessage(
                        thinkingBubble,
                        getString(R.string.chat_record_save_failed),
                        false);
                return;
            }
            completeAssistantMessage(
                    thinkingBubble,
                    buildRecordConfirmation(drafts, updates, profileUpdate),
                    true);
            loadFoodPreferences();
            loadRecentRecordReferences(null);
            recordController.refresh();
        });
    }

    private String buildRecordConfirmation(
            List<RecordDraft> drafts,
            List<RecordUpdate> updates,
            ProfileUpdate profileUpdate) {
        List<String> messages = new ArrayList<>();
        for (RecordDraft draft : drafts) {
            if (draft.getType() == RecordDraft.Type.WEIGHT) {
                messages.add(getString(R.string.chat_weight_saved, draft.getWeight()));
            } else if (draft.getType() == RecordDraft.Type.DIET) {
                messages.add(getString(
                        R.string.chat_diet_saved,
                        draft.getFoodName(),
                        draft.getCalories(),
                        draft.getMealType()));
            } else {
                messages.add(getString(
                        R.string.chat_exercise_saved,
                        draft.getActivityName(),
                        draft.getDurationMinutes(),
                        draft.getCaloriesBurned()));
            }
        }
        for (RecordUpdate update : updates) {
            if (update.getType() == RecordDraft.Type.WEIGHT) {
                messages.add(getString(
                        R.string.chat_weight_updated, update.getWeight()));
            } else if (update.getType() == RecordDraft.Type.DIET) {
                messages.add(getString(
                        R.string.chat_diet_updated,
                        update.getFoodName(),
                        update.getCalories(),
                        update.getMealType()));
            } else {
                messages.add(getString(
                        R.string.chat_exercise_updated,
                        update.getActivityName(),
                        update.getDurationMinutes(),
                        update.getCaloriesBurned()));
            }
        }
        if (profileUpdate != null) {
            messages.add(getString(R.string.chat_profile_updated));
        }
        return String.join("\n", messages);
    }

    private void completeAssistantMessage(
            TextView thinkingBubble,
            String content,
            boolean persist) {
        setSending(false);
        removeMessageBubble(thinkingBubble);
        addChatMessage(content, false);
        if (persist) {
            ChatMessage assistantMessage =
                    new ChatMessage(ChatMessage.ROLE_ASSISTANT, content);
            remember(assistantMessage);
            localDataRepository.saveChatMessage(assistantMessage, error -> {
                // The response is already visible if persistence fails.
            });
        }
    }

    private TextView addChatMessage(String message, boolean fromUser) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity((fromUser ? Gravity.END : Gravity.START) | Gravity.TOP);

        TextView bubble = new TextView(this);
        bubble.setText(message);
        bubble.setTextAppearance(R.style.TextAppearance_WeightLoss_Body);
        bubble.setLineSpacing(dp(3), 1f);
        bubble.setPadding(dp(16), dp(12), dp(16), dp(12));
        bubble.setBackgroundResource(fromUser
                ? R.drawable.bg_message_user
                : R.drawable.bg_message_ai);
        bubble.setMaxWidth((int) (getResources().getDisplayMetrics().widthPixels * 0.72f));

        if (!fromUser) {
            TextView avatar = new TextView(this);
            avatar.setText(R.string.avatar_ai);
            avatar.setTextColor(getColor(R.color.on_accent));
            avatar.setTextSize(11);
            avatar.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            avatar.setGravity(Gravity.CENTER);
            avatar.setBackgroundResource(R.drawable.bg_avatar_ai);
            row.addView(avatar, new LinearLayout.LayoutParams(dp(36), dp(36)));

            LinearLayout.LayoutParams bubbleParams =
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
            bubbleParams.setMargins(dp(10), 0, dp(42), 0);
            row.addView(bubble, bubbleParams);
        } else {
            row.addView(bubble);
        }

        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = dp(10);
        chatMessages.addView(row, rowParams);
        chatScroll.post(() -> chatScroll.fullScroll(View.FOCUS_DOWN));
        return bubble;
    }

    private void removeMessageBubble(TextView bubble) {
        View parent = (View) bubble.getParent();
        if (parent != null) {
            chatMessages.removeView(parent);
        }
    }

    private void remember(ChatMessage message) {
        conversation.add(message);
        if (conversation.size() > MAX_SESSION_MESSAGES) {
            conversation.remove(0);
        }
    }

    private void setSending(boolean sending) {
        isSending = sending;
        chatSend.setEnabled(historyReady && !sending);
        chatSend.setAlpha(sending ? 0.45f : 1f);
    }

    private void loadChatHistory() {
        historyReady = false;
        chatSend.setEnabled(false);
        chatSend.setAlpha(0.45f);
        localDataRepository.loadRecentChatMessages(100, new LocalDataRepository.ChatHistoryCallback() {
            @Override
            public void onLoaded(List<ChatMessage> messages) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                for (ChatMessage message : messages) {
                    remember(message);
                    addChatMessage(message.getContent(), ChatMessage.ROLE_USER.equals(message.getRole()));
                }
                historyReady = true;
                setSending(false);
                chatScroll.post(() -> chatScroll.fullScroll(View.FOCUS_DOWN));
            }

            @Override
            public void onError(Throwable error) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                historyReady = true;
                setSending(false);
                Toast.makeText(MainActivity.this,
                        R.string.chat_history_load_failed,
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadFoodPreferences() {
        localDataRepository.loadTopFavoriteFoodNames(5,
                new LocalDataRepository.FoodPreferenceCallback() {
                    @Override
                    public void onLoaded(List<String> loadedFoods) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        favoriteFoods.clear();
                        favoriteFoods.addAll(loadedFoods);
                    }

                    @Override
                    public void onError(Throwable error) {
                        // Personalization is optional; chat should still work without it.
                    }
                });
    }

    private void loadRecentRecordReferences(Runnable onComplete) {
        localDataRepository.loadRecentRecordReferences(10,
                new LocalDataRepository.RecordReferenceCallback() {
                    @Override
                    public void onLoaded(List<RecordReference> references) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        recentRecords.clear();
                        recentRecords.addAll(references);
                        if (onComplete != null) {
                            onComplete.run();
                        }
                    }

                    @Override
                    public void onError(Throwable error) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        if (onComplete != null) {
                            onComplete.run();
                        }
                    }
                });
    }

    private String chatErrorMessage(int statusCode) {
        if (statusCode == 401 || statusCode == 403) {
            return getString(R.string.chat_key_invalid);
        }
        if (statusCode == 402 || statusCode == 429) {
            return getString(R.string.chat_rate_limited);
        }
        if (statusCode == DeepSeekChatRepository.ResultCallback.NETWORK_ERROR) {
            return getString(R.string.chat_network_error);
        }
        if (statusCode == DeepSeekChatRepository.ResultCallback.UNKNOWN_ERROR) {
            return getString(R.string.chat_request_failed);
        }
        if (statusCode == DeepSeekChatRepository.ResultCallback.EMPTY_RESPONSE) {
            return getString(R.string.chat_empty_response);
        }
        return getString(R.string.chat_service_error, statusCode);
    }

    private void hideKeyboard() {
        InputMethodManager manager =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (manager != null) {
            manager.hideSoftInputFromWindow(chatInput.getWindowToken(), 0);
        }
    }

    private void setupUser() {
        View apiKeys = findViewById(R.id.user_api_keys);
        View about = findViewById(R.id.user_about);

        apiKeys.setOnClickListener(view -> showApiKeysDialog());
        about.setOnClickListener(view -> showAboutDialog());
    }

    private void showApiKeysDialog() {
        View content = LayoutInflater.from(this).inflate(R.layout.dialog_api_keys, null, false);
        EditText deepSeekInput = content.findViewById(R.id.input_deepseek_key);
        EditText qwenInput = content.findViewById(R.id.input_qwen_key);
        ApiKeyStore store = new ApiKeyStore(this);

        deepSeekInput.setText(store.getDeepSeekKey());
        qwenInput.setText(store.getQwenKey());

        new AlertDialog.Builder(this)
                .setTitle(R.string.api_dialog_title)
                .setView(content)
                .setNegativeButton(R.string.api_cancel, null)
                .setPositiveButton(R.string.api_save, (dialog, which) -> {
                    store.save(
                            deepSeekInput.getText().toString().trim(),
                            qwenInput.getText().toString().trim());
                    Toast.makeText(this, R.string.api_saved, Toast.LENGTH_SHORT).show();
                    refreshBalance();
                })
                .show();
    }

    private void refreshBalance() {
        String apiKey = new ApiKeyStore(this).getDeepSeekKey().trim();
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
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    String symbol = "CNY".equalsIgnoreCase(currency)
                            ? "¥"
                            : (currency == null || currency.isEmpty()
                            ? ""
                            : currency + " ");
                    balanceValue.setText(getString(
                            R.string.user_balance_amount, symbol, amount));
                    balanceHint.setText(R.string.user_balance_hint);
                });
            }

            @Override
            public void onFailure(int statusCode) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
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

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.about_title)
                .setMessage(R.string.about_message)
                .setPositiveButton(R.string.about_close, null)
                .show();
    }

    private static final class PendingImage {
        private final Uri uri;
        private final Bitmap bitmap;

        private PendingImage(Uri uri, Bitmap bitmap) {
            this.uri = uri;
            this.bitmap = bitmap;
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
