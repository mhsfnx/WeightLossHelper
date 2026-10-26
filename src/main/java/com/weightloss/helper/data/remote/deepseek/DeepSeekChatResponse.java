package com.weightloss.helper.data.remote.deepseek;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * The fields needed from DeepSeek's chat-completions response.
 */
public final class DeepSeekChatResponse {

    private List<Choice> choices;

    public DeepSeekChatResult toResult() {
        if (choices == null || choices.isEmpty()) {
            return new DeepSeekChatResult("", null);
        }
        Choice choice = choices.get(0);
        if (choice == null || choice.message == null) {
            return new DeepSeekChatResult("", null);
        }
        return new DeepSeekChatResult(
                choice.message.content,
                choice.message.toolCalls);
    }

    private static final class Choice {
        private Message message;
    }

    private static final class Message {
        private String content;

        @SerializedName("tool_calls")
        private List<DeepSeekToolCall> toolCalls;
    }
}
