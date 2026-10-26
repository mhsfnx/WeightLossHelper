package com.weightloss.helper.data.remote.qwen;

import java.util.List;

/**
 * Text returned by Qwen-VL.
 */
public final class QwenVisionResponse {

    private List<Choice> choices;

    public String firstContent() {
        if (choices == null || choices.isEmpty()
                || choices.get(0) == null || choices.get(0).message == null
                || choices.get(0).message.content == null) {
            return "";
        }
        return choices.get(0).message.content.trim();
    }

    private static final class Choice {
        private Message message;
    }

    private static final class Message {
        private String content;
    }
}
