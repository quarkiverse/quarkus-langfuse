package io.quarkiverse.aitelemetry.langfuse.api.deletion;

import io.quarkiverse.aitelemetry.langfuse.util.ValidationUtils;

record DefaultNotFound(String identifier) implements DeletionOutcome.NotFound {

    DefaultNotFound {
        ValidationUtils.ensureNotBlank(identifier, "Identifier");
    }
}
