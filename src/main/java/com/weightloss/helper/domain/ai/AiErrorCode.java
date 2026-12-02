package com.weightloss.helper.domain.ai;

/**
 * Provider-neutral error codes understood by UI controllers.
 */
public final class AiErrorCode {
    public static final int NETWORK_ERROR = 0;
    public static final int EMPTY_RESPONSE = -1;
    public static final int UNKNOWN_ERROR = -2;
    public static final int IMAGE_ERROR = -3;

    private AiErrorCode() {
    }
}
