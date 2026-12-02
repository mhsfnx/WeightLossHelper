package com.weightloss.helper.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One message in the current AI conversation.
 */
public final class ChatMessage {

    public static final String ROLE_USER = "user";
    public static final String ROLE_ASSISTANT = "assistant";

    private final String role;
    private final String content;
    private final List<ChatImageAttachment> images;

    public ChatMessage(String role, String content) {
        this(role, content, Collections.emptyList());
    }

    public ChatMessage(
            String role,
            String content,
            List<ChatImageAttachment> images) {
        this.role = role;
        this.content = content;
        this.images = Collections.unmodifiableList(new ArrayList<>(images));
    }

    public String getRole() {
        return role;
    }

    public String getContent() {
        return content;
    }

    public List<ChatImageAttachment> getImages() {
        return images;
    }

    public boolean hasImages() {
        return !images.isEmpty();
    }
}
