package com.weightloss.helper.data.remote.deepseek;

/**
 * A tool call returned in a DeepSeek assistant message.
 */
public final class DeepSeekToolCall {

    private String id;
    private String type;
    private DeepSeekFunctionCall function;

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public DeepSeekFunctionCall getFunction() {
        return function;
    }
}
