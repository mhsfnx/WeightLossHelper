package com.weightloss.helper.ui.chat;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.weightloss.helper.R;
import com.weightloss.helper.app.AppContainer;
import com.weightloss.helper.app.AiModelRegistry;
import com.weightloss.helper.data.local.AiModelPreferences;
import com.weightloss.helper.data.local.ApiKeyStore;
import com.weightloss.helper.data.local.storage.ChatImageStore;
import com.weightloss.helper.domain.ai.AiChatRequest;
import com.weightloss.helper.domain.ai.AiChatResponse;
import com.weightloss.helper.domain.ai.AiErrorCode;
import com.weightloss.helper.domain.ai.TextAiService;
import com.weightloss.helper.domain.ai.VisionAiService;
import com.weightloss.helper.domain.model.ChatImageAttachment;
import com.weightloss.helper.domain.model.ChatMessage;
import com.weightloss.helper.domain.model.DailyDietContext;
import com.weightloss.helper.domain.model.RecordDraft;
import com.weightloss.helper.domain.model.RecordReference;
import com.weightloss.helper.domain.model.RecordUpdate;
import com.weightloss.helper.domain.repository.ChatRepository;
import com.weightloss.helper.domain.repository.DietRepository;
import com.weightloss.helper.domain.repository.FoodPreferenceRepository;
import com.weightloss.helper.domain.usecase.AiToolExecutor;
import com.weightloss.helper.domain.usecase.ToolExecutionError;
import com.weightloss.helper.domain.usecase.ToolExecutionResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Owns AI conversation state, request orchestration, and chat rendering.
 */
public final class ChatController {

    private static final int MAX_SESSION_MESSAGES = 40;

    private final Activity activity;
    private final ChatRepository chatDataRepository;
    private final DietRepository dietRepository;
    private final FoodPreferenceRepository foodPreferenceRepository;
    private final AiModelRegistry modelRegistry;
    private final AiModelPreferences modelPreferences;
    private final AiToolExecutor toolExecutor;
    private final ApiKeyStore apiKeyStore;
    private final ChatImageStore chatImageStore;
    private final ImageAttachmentController imageAttachmentController;
    private final Runnable onRecordDataChanged;
    private final List<ChatMessage> conversation = new ArrayList<>();
    private final List<String> favoriteFoods = new ArrayList<>();
    private final List<RecordReference> recentRecords = new ArrayList<>();

    private final ScrollView chatScroll;
    private final LinearLayout chatMessages;
    private final EditText chatInput;
    private final ImageButton chatSend;

    private DailyDietContext dailyDietContext = new DailyDietContext(0, null);
    private boolean historyReady;
    private boolean sending;

    public ChatController(
            Activity activity,
            AppContainer container,
            View root,
            Runnable onRecordDataChanged) {
        this.activity = activity;
        chatDataRepository = container.chatRepository();
        dietRepository = container.dietRepository();
        foodPreferenceRepository = container.foodPreferenceRepository();
        modelRegistry = container.aiModelRegistry();
        modelPreferences = container.aiModelPreferences();
        toolExecutor = container.aiToolExecutor();
        apiKeyStore = container.apiKeyStore();
        chatImageStore = container.chatImageStore();
        this.onRecordDataChanged = onRecordDataChanged;
        imageAttachmentController = new ImageAttachmentController(activity, root);

        chatScroll = root.findViewById(R.id.chat_scroll);
        chatMessages = root.findViewById(R.id.chat_messages);
        chatInput = root.findViewById(R.id.chat_input);
        chatSend = root.findViewById(R.id.chat_send);
    }

    public void initialize() {
        imageAttachmentController.setInputEnabled(false);
        chatSend.setOnClickListener(view -> submitChatMessage());
        chatInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                submitChatMessage();
                return true;
            }
            return false;
        });
        loadChatHistory();
        loadFoodPreferences();
    }

    public void cancel() {
        modelRegistry.cancelAll();
        imageAttachmentController.dispose();
    }

    public boolean onRequestPermissionsResult(int requestCode, int[] grantResults) {
        return imageAttachmentController.onRequestPermissionsResult(requestCode, grantResults);
    }

    public boolean onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        return imageAttachmentController.onActivityResult(requestCode, resultCode, data);
    }

    private void submitChatMessage() {
        String message = chatInput.getText().toString().trim();
        boolean hasImages = imageAttachmentController.hasPendingImages();
        if (message.isEmpty() && !hasImages) {
            Toast.makeText(activity, R.string.chat_empty_message, Toast.LENGTH_SHORT).show();
            return;
        }
        if (sending) {
            Toast.makeText(activity, R.string.chat_wait_for_reply, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!historyReady) {
            Toast.makeText(activity, R.string.chat_history_loading, Toast.LENGTH_SHORT).show();
            return;
        }
        if (hasImages) {
            sendPendingImageMessage(message);
            return;
        }

        addChatMessage(message, true);
        chatInput.setText("");
        chatDataRepository.saveMessage(
                new ChatMessage(ChatMessage.ROLE_USER, message),
                error -> {
                    // A storage failure should not prevent the current AI request.
                });

        String providerId = modelPreferences.getTextProviderId();
        String apiKey = apiKeyStore.getKeyForProvider(providerId).trim();
        if (apiKey.isEmpty()) {
            addChatMessage(activity.getString(R.string.chat_missing_key), false);
            return;
        }
        TextAiService textService;
        try {
            textService = modelRegistry.getTextService(providerId);
        } catch (IllegalArgumentException error) {
            addChatMessage(activity.getString(R.string.chat_request_failed), false);
            return;
        }

        remember(new ChatMessage(ChatMessage.ROLE_USER, message));
        TextView thinkingBubble = addChatMessage(
                activity.getString(R.string.chat_thinking), false);
        thinkingBubble.setAlpha(0.62f);
        setSending(true);
        prepareAndSendChat(
                textService, apiKey, thinkingBubble, new ArrayList<>(conversation));
    }

    private void sendPendingImageMessage(String text) {
        List<ImageAttachmentController.ImageAttachment> images =
                imageAttachmentController.takePendingImages();
        int imageCount = images.size();
        String userContent = text.isEmpty()
                ? activity.getString(R.string.chat_image_count_message, imageCount)
                : activity.getString(R.string.chat_image_text_message, text, imageCount);

        addChatMessage(userContent, true);
        for (ImageAttachmentController.ImageAttachment image : images) {
            addImageMessage(image.getBitmap());
        }
        chatInput.setText("");
        setSending(true);

        List<Uri> sourceUris = new ArrayList<>(imageCount);
        for (ImageAttachmentController.ImageAttachment image : images) {
            sourceUris.add(image.getUri());
        }
        chatImageStore.persistAll(sourceUris, new ChatImageStore.PersistCallback() {
            @Override
            public void onSaved(List<ChatImageAttachment> storedImages) {
                deleteTemporaryImages(images);
                ChatMessage userMessage = new ChatMessage(
                        ChatMessage.ROLE_USER,
                        userContent,
                        storedImages);
                remember(userMessage);
                chatDataRepository.saveMessage(userMessage, error -> {
                    // The current message remains visible if history persistence fails.
                });
                if (activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                continueImageAnalysis(text, imageCount, storedImages);
            }

            @Override
            public void onError(Throwable error) {
                deleteTemporaryImages(images);
                if (activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                setSending(false);
                addChatMessage(
                        activity.getString(R.string.chat_image_storage_failed),
                        false);
            }
        });
    }

    private void continueImageAnalysis(
            String text,
            int imageCount,
            List<ChatImageAttachment> storedImages) {
        String textProviderId = modelPreferences.getTextProviderId();
        String visionProviderId = modelPreferences.getVisionProviderId();
        String textKey = apiKeyStore.getKeyForProvider(textProviderId).trim();
        if (textKey.isEmpty()) {
            setSending(false);
            addChatMessage(activity.getString(R.string.chat_missing_key), false);
            return;
        }
        String visionKey = apiKeyStore.getKeyForProvider(visionProviderId).trim();
        if (visionKey.isEmpty()) {
            setSending(false);
            addChatMessage(activity.getString(R.string.chat_qwen_missing_key), false);
            return;
        }
        TextAiService textService;
        VisionAiService visionService;
        try {
            textService = modelRegistry.getTextService(textProviderId);
            visionService = modelRegistry.getVisionService(visionProviderId);
        } catch (IllegalArgumentException error) {
            setSending(false);
            addChatMessage(activity.getString(R.string.chat_request_failed), false);
            return;
        }

        String description = text.isEmpty()
                ? activity.getString(R.string.chat_no_image_description)
                : text;
        List<Uri> imageUris = new ArrayList<>(imageCount);
        try {
            for (ChatImageAttachment image : storedImages) {
                imageUris.add(chatImageStore.uriFor(image));
            }
        } catch (IllegalArgumentException error) {
            setSending(false);
            addChatMessage(
                    activity.getString(R.string.chat_image_storage_failed),
                    false);
            return;
        }

        TextView thinkingBubble = addChatMessage(
                activity.getString(R.string.chat_recognizing_image), false);
        thinkingBubble.setAlpha(0.62f);
        visionService.analyze(
                visionKey,
                imageUris,
                text,
                new VisionAiService.Callback() {
                    @Override
                    public void onSuccess(String analysis) {
                        if (activity.isFinishing() || activity.isDestroyed()) {
                            return;
                        }
                        thinkingBubble.setText(R.string.chat_thinking);
                        List<ChatMessage> outgoing = new ArrayList<>(conversation);
                        outgoing.set(outgoing.size() - 1, new ChatMessage(
                                ChatMessage.ROLE_USER,
                                activity.getString(
                                        R.string.chat_image_analysis_prompt,
                                        imageCount,
                                        description,
                                        analysis)));
                        prepareAndSendChat(textService, textKey, thinkingBubble, outgoing);
                    }

                    @Override
                    public void onFailure(int statusCode, String detail) {
                        if (activity.isFinishing() || activity.isDestroyed()) {
                            return;
                        }
                        setSending(false);
                        removeMessageBubble(thinkingBubble);
                        addChatMessage(qwenErrorMessage(statusCode, detail), false);
                    }
                });
    }

    private void deleteTemporaryImages(
            List<ImageAttachmentController.ImageAttachment> images) {
        for (ImageAttachmentController.ImageAttachment image : images) {
            image.deleteTemporaryFile();
        }
    }

    private String qwenErrorMessage(int statusCode, String detail) {
        if (statusCode == 401 || statusCode == 403) {
            return activity.getString(R.string.chat_qwen_key_invalid);
        }
        if (statusCode == 429) {
            return activity.getString(R.string.chat_qwen_rate_limited);
        }
        if (statusCode == AiErrorCode.NETWORK_ERROR) {
            return activity.getString(R.string.chat_qwen_network_error);
        }
        if (statusCode == AiErrorCode.IMAGE_ERROR) {
            return activity.getString(R.string.chat_image_failed);
        }
        if (!detail.isEmpty()) {
            return activity.getString(R.string.chat_qwen_server_error, statusCode, detail);
        }
        return activity.getString(R.string.chat_qwen_analysis_failed);
    }

    private void prepareAndSendChat(
            TextAiService textService,
            String apiKey,
            TextView thinkingBubble,
            List<ChatMessage> outgoingConversation) {
        loadRecentRecordReferences(() ->
                dietRepository.loadTodayContext(
                        new DietRepository.DailyDietCallback() {
                            @Override
                            public void onLoaded(DailyDietContext context) {
                                if (activity.isFinishing() || activity.isDestroyed()) {
                                    return;
                                }
                                dailyDietContext = context;
                                sendChatRequest(
                                        textService,
                                        apiKey,
                                        thinkingBubble,
                                        outgoingConversation);
                            }

                            @Override
                            public void onError(Throwable error) {
                                if (activity.isFinishing() || activity.isDestroyed()) {
                                    return;
                                }
                                dailyDietContext = new DailyDietContext(0, null);
                                sendChatRequest(
                                        textService,
                                        apiKey,
                                        thinkingBubble,
                                        outgoingConversation);
                            }
                        }));
    }

    private void sendChatRequest(
            TextAiService textService,
            String apiKey,
            TextView thinkingBubble,
            List<ChatMessage> outgoingConversation) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        AiChatRequest request = new AiChatRequest(
                outgoingConversation,
                favoriteFoods,
                recentRecords,
                dailyDietContext);
        textService.complete(
                apiKey,
                request,
                new TextAiService.Callback() {
                    @Override
                    public void onSuccess(AiChatResponse result) {
                        activity.runOnUiThread(() -> {
                            if (activity.isFinishing() || activity.isDestroyed()) {
                                return;
                            }
                            if (result.hasToolInvocations()) {
                                handleToolCalls(thinkingBubble, result);
                            } else {
                                completeAssistantMessage(
                                        thinkingBubble, result.getContent(), true);
                            }
                        });
                    }

                    @Override
                    public void onFailure(int statusCode) {
                        activity.runOnUiThread(() -> {
                            if (activity.isFinishing() || activity.isDestroyed()) {
                                return;
                            }
                            setSending(false);
                            removeMessageBubble(thinkingBubble);
                            addChatMessage(chatErrorMessage(statusCode), false);
                        });
                    }
                });
    }

    private void handleToolCalls(TextView thinkingBubble, AiChatResponse response) {
        toolExecutor.execute(response, (result, error) -> activity.runOnUiThread(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (error != null) {
                int message = error.getKind() == ToolExecutionError.Kind.PARSE_ERROR
                        ? R.string.chat_record_parse_error
                        : R.string.chat_record_save_failed;
                completeAssistantMessage(
                        thinkingBubble, activity.getString(message), false);
                return;
            }
            if (result == null || !result.hasActions()) {
                String fallback = response.getContent().isEmpty()
                        ? activity.getString(R.string.chat_record_parse_error)
                        : response.getContent();
                completeAssistantMessage(
                        thinkingBubble, fallback, !response.getContent().isEmpty());
                return;
            }
            completeAssistantMessage(
                    thinkingBubble,
                    combineAssistantContent(
                            response.getContent(),
                            buildRecordConfirmation(result)),
                    true);
            loadFoodPreferences();
            loadRecentRecordReferences(null);
            if (onRecordDataChanged != null) {
                onRecordDataChanged.run();
            }
        }));
    }

    private String buildRecordConfirmation(ToolExecutionResult result) {
        List<String> messages = new ArrayList<>();
        for (RecordDraft draft : result.getInserts()) {
            if (draft.getType() == RecordDraft.Type.WEIGHT) {
                messages.add(activity.getString(
                        R.string.chat_weight_saved, draft.getWeight()));
            } else if (draft.getType() == RecordDraft.Type.DIET) {
                messages.add(activity.getString(
                        R.string.chat_diet_saved,
                        draft.getFoodName(),
                        draft.getCalories(),
                        draft.getMealType()));
            } else {
                messages.add(activity.getString(
                        R.string.chat_exercise_saved,
                        draft.getActivityName(),
                        draft.getDurationMinutes(),
                        draft.getCaloriesBurned()));
            }
        }
        for (RecordUpdate update : result.getUpdates()) {
            if (update.getType() == RecordDraft.Type.WEIGHT) {
                messages.add(activity.getString(
                        R.string.chat_weight_updated, update.getWeight()));
            } else if (update.getType() == RecordDraft.Type.DIET) {
                messages.add(activity.getString(
                        R.string.chat_diet_updated,
                        update.getFoodName(),
                        update.getCalories(),
                        update.getMealType()));
            } else {
                messages.add(activity.getString(
                        R.string.chat_exercise_updated,
                        update.getActivityName(),
                        update.getDurationMinutes(),
                        update.getCaloriesBurned()));
            }
        }
        if (result.getProfileUpdate() != null) {
            messages.add(activity.getString(R.string.chat_profile_updated));
        }
        return String.join("\n", messages);
    }

    private String combineAssistantContent(String modelContent, String confirmation) {
        if (modelContent == null || modelContent.trim().isEmpty()) {
            return confirmation;
        }
        return confirmation + "\n\n" + modelContent.trim();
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
            chatDataRepository.saveMessage(assistantMessage, error -> {
                // The response is already visible if persistence fails.
            });
        }
    }

    private TextView addChatMessage(String message, boolean fromUser) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity((fromUser ? Gravity.END : Gravity.START) | Gravity.TOP);

        TextView bubble = new TextView(activity);
        bubble.setText(message);
        bubble.setTextAppearance(R.style.TextAppearance_WeightLoss_Body);
        bubble.setLineSpacing(dp(3), 1f);
        bubble.setPadding(dp(16), dp(12), dp(16), dp(12));
        bubble.setBackgroundResource(fromUser
                ? R.drawable.bg_message_user
                : R.drawable.bg_message_ai);
        bubble.setMaxWidth(
                (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.72f));

        if (!fromUser) {
            TextView avatar = new TextView(activity);
            avatar.setText(R.string.avatar_ai);
            avatar.setTextColor(activity.getColor(R.color.on_accent));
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

    private void addImageMessage(Bitmap bitmap) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.END);

        ImageView image = new ImageView(activity);
        image.setImageBitmap(bitmap);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackgroundResource(R.drawable.bg_chat_image);
        image.setClipToOutline(true);
        image.setContentDescription(
                activity.getString(R.string.chat_image_content_description));

        row.addView(image, new LinearLayout.LayoutParams(dp(220), dp(220)));
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = dp(10);
        chatMessages.addView(row, rowParams);
        chatScroll.post(() -> chatScroll.fullScroll(View.FOCUS_DOWN));
    }

    private void addStoredImageMessage(ChatImageAttachment attachment) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.END);

        ImageView image = new ImageView(activity);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackgroundResource(R.drawable.bg_chat_image);
        image.setClipToOutline(true);
        image.setContentDescription(
                activity.getString(R.string.chat_image_content_description));

        row.addView(image, new LinearLayout.LayoutParams(dp(220), dp(220)));
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = dp(10);
        chatMessages.addView(row, rowParams);

        chatImageStore.loadThumbnail(
                attachment.getStorageKey(),
                dp(220),
                bitmap -> {
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                    if (bitmap == null) {
                        image.setAlpha(0.3f);
                        image.setContentDescription(
                                activity.getString(R.string.chat_image_missing));
                    } else {
                        image.setImageBitmap(bitmap);
                    }
                });
        chatScroll.post(() -> chatScroll.fullScroll(View.FOCUS_DOWN));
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

    private void setSending(boolean value) {
        sending = value;
        chatSend.setEnabled(historyReady && !value);
        chatSend.setAlpha(value ? 0.45f : 1f);
        imageAttachmentController.setInputEnabled(historyReady && !value);
    }

    private void loadChatHistory() {
        historyReady = false;
        chatSend.setEnabled(false);
        chatSend.setAlpha(0.45f);
        imageAttachmentController.setInputEnabled(false);
        chatDataRepository.loadRecentMessages(100, new ChatRepository.HistoryCallback() {
            @Override
            public void onLoaded(List<ChatMessage> messages) {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                for (ChatMessage message : messages) {
                    remember(message);
                    addChatMessage(
                            message.getContent(),
                            ChatMessage.ROLE_USER.equals(message.getRole()));
                    for (ChatImageAttachment image : message.getImages()) {
                        addStoredImageMessage(image);
                    }
                }
                historyReady = true;
                setSending(false);
                chatScroll.post(() -> chatScroll.fullScroll(View.FOCUS_DOWN));
            }

            @Override
            public void onError(Throwable error) {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                historyReady = true;
                setSending(false);
                Toast.makeText(
                        activity,
                        R.string.chat_history_load_failed,
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadFoodPreferences() {
        foodPreferenceRepository.loadTopFavoriteFoodNames(
                5,
                new FoodPreferenceRepository.FoodPreferenceCallback() {
                    @Override
                    public void onLoaded(List<String> loadedFoods) {
                        if (activity.isFinishing() || activity.isDestroyed()) {
                            return;
                        }
                        favoriteFoods.clear();
                        favoriteFoods.addAll(loadedFoods);
                    }

                    @Override
                    public void onError(Throwable error) {
                        // Personalization is optional.
                    }
                });
    }

    private void loadRecentRecordReferences(Runnable onComplete) {
        chatDataRepository.loadRecentRecordReferences(
                10,
                new ChatRepository.RecordReferenceCallback() {
                    @Override
                    public void onLoaded(List<RecordReference> references) {
                        if (activity.isFinishing() || activity.isDestroyed()) {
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
                        if (activity.isFinishing() || activity.isDestroyed()) {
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
            return activity.getString(R.string.chat_key_invalid);
        }
        if (statusCode == 402 || statusCode == 429) {
            return activity.getString(R.string.chat_rate_limited);
        }
        if (statusCode == AiErrorCode.NETWORK_ERROR) {
            return activity.getString(R.string.chat_network_error);
        }
        if (statusCode == AiErrorCode.UNKNOWN_ERROR) {
            return activity.getString(R.string.chat_request_failed);
        }
        if (statusCode == AiErrorCode.EMPTY_RESPONSE) {
            return activity.getString(R.string.chat_empty_response);
        }
        return activity.getString(R.string.chat_service_error, statusCode);
    }

    private int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
