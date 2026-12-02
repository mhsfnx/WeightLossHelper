package com.weightloss.helper.domain.usecase;

/**
 * Distinguishes invalid model output from local persistence failure.
 */
public final class ToolExecutionError extends Exception {

    public enum Kind {
        PARSE_ERROR,
        STORAGE_ERROR
    }

    private final Kind kind;

    public ToolExecutionError(Kind kind, Throwable cause) {
        super(cause);
        this.kind = kind;
    }

    public Kind getKind() {
        return kind;
    }
}
