package com.weightloss.helper.data.remote.deepseek;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Normalized assistant response containing text and optional function calls.
 */
public final class DeepSeekChatResult {

    private final String content;
    private final List<DeepSeekToolCall> toolCalls;

    public DeepSeekChatResult(String content, List<DeepSeekToolCall> toolCalls) {
        this.content = content == null ? "" : content.trim();
        this.toolCalls = toolCalls == null
                ? Collections.emptyList()
                : new ArrayList<>(toolCalls);
    }

    public String getContent() {
        return content;
    }

    public List<DeepSeekToolCall> getToolCalls() {
        return Collections.unmodifiableList(toolCalls);
    }

    public boolean hasToolCalls() {
        return !toolCalls.isEmpty();
    }
}
