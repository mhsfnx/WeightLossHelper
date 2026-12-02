package com.weightloss.helper.domain.ai;

/**
 * Provider-neutral function invocation requested by a language model.
 */
public final class AiToolInvocation {

    private final String callId;
    private final String functionName;
    private final String argumentsJson;

    public AiToolInvocation(
            String callId,
            String functionName,
            String argumentsJson) {
        this.callId = callId;
        this.functionName = functionName;
        this.argumentsJson = argumentsJson;
    }

    public String getCallId() {
        return callId;
    }

    public String getFunctionName() {
        return functionName;
    }

    public String getArgumentsJson() {
        return argumentsJson;
    }
}
