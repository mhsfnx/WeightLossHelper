package com.weightloss.helper.domain.usecase;

import com.weightloss.helper.domain.ai.AiChatResponse;
import com.weightloss.helper.domain.ai.AiToolInvocation;
import com.weightloss.helper.domain.model.AiTimeContext;
import com.weightloss.helper.domain.model.ProfileUpdate;
import com.weightloss.helper.domain.model.RecordDraft;
import com.weightloss.helper.domain.model.RecordUpdate;
import com.weightloss.helper.domain.repository.AiRecordRepository;

import java.util.List;

/**
 * Parses and applies all tool calls from a provider-neutral chat response.
 */
public final class AiToolExecutor {

    private final AiToolCallInterpreter interpreter;
    private final AiRecordRepository aiRecordRepository;

    public AiToolExecutor(
            AiToolCallInterpreter interpreter,
            AiRecordRepository aiRecordRepository) {
        this.interpreter = interpreter;
        this.aiRecordRepository = aiRecordRepository;
    }

    public void execute(AiChatResponse response, Callback callback) {
        List<AiToolInvocation> invocations = response.getToolInvocations();
        if (invocations.isEmpty()) {
            callback.onComplete(
                    new ToolExecutionResult(
                            java.util.Collections.emptyList(),
                            java.util.Collections.emptyList(),
                            null),
                    null);
            return;
        }

        List<RecordDraft> inserts;
        List<RecordUpdate> updates;
        ProfileUpdate profileUpdate;
        try {
            AiTimeContext timeContext = AiTimeContext.now();
            inserts = interpreter.interpret(invocations, timeContext);
            updates = interpreter.interpretUpdates(invocations, timeContext);
            profileUpdate = interpreter.interpretProfileUpdate(
                    invocations,
                    timeContext);
        } catch (RuntimeException error) {
            callback.onComplete(
                    null,
                    new ToolExecutionError(ToolExecutionError.Kind.PARSE_ERROR, error));
            return;
        }

        ToolExecutionResult result =
                new ToolExecutionResult(inserts, updates, profileUpdate);
        if (!result.hasActions()) {
            callback.onComplete(result, null);
            return;
        }

        aiRecordRepository.applyOperations(
                inserts,
                updates,
                profileUpdate,
                (ignored, error) -> {
                    if (error != null) {
                        callback.onComplete(
                                null,
                                new ToolExecutionError(
                                        ToolExecutionError.Kind.STORAGE_ERROR,
                                        error));
                    } else {
                        callback.onComplete(result, null);
                    }
                });
    }

    public interface Callback {
        void onComplete(ToolExecutionResult result, ToolExecutionError error);
    }
}
