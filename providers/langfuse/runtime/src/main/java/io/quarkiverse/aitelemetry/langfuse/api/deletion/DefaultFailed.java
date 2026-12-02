package io.quarkiverse.aitelemetry.langfuse.api.deletion;

import io.quarkiverse.aitelemetry.langfuse.util.ValidationUtils;

record DefaultFailed(String identifier, Throwable cause) implements DeletionOutcome.Failed {

    DefaultFailed {
        ValidationUtils.ensureNotBlank(identifier, "Identifier");
        ValidationUtils.ensureNotNull(cause, "Cause");
    }
}
