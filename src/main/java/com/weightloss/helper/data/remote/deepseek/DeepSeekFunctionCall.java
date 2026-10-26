package com.weightloss.helper.data.remote.deepseek;

/**
 * Function name and JSON arguments requested by DeepSeek.
 */
public final class DeepSeekFunctionCall {

    private String name;
    private String arguments;

    public String getName() {
        return name;
    }

    public String getArguments() {
        return arguments;
    }
}
