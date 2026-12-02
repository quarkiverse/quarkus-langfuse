package io.quarkiverse.aitelemetry.langfuse.api.deletion;

import io.quarkiverse.aitelemetry.langfuse.util.ValidationUtils;

record DefaultDeleted(String identifier) implements DeletionOutcome.Deleted {

    DefaultDeleted {
        ValidationUtils.ensureNotBlank(identifier, "Identifier");
    }
}
