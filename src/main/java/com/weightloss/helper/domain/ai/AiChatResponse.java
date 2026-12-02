package com.weightloss.helper.domain.ai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Provider-neutral text-model response with optional tool invocations.
 */
public final class AiChatResponse {

    private final String content;
    private final List<AiToolInvocation> toolInvocations;

    public AiChatResponse(String content, List<AiToolInvocation> toolInvocations) {
        this.content = content == null ? "" : content.trim();
        this.toolInvocations = toolInvocations == null
                ? Collections.emptyList()
                : new ArrayList<>(toolInvocations);
    }

    public String getContent() {
        return content;
    }

    public List<AiToolInvocation> getToolInvocations() {
        return Collections.unmodifiableList(toolInvocations);
    }

    public boolean hasToolInvocations() {
        return !toolInvocations.isEmpty();
    }
}
