package io.quarkiverse.aitelemetry.langfuse.runtime.otel;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.common.KeyValue;
import io.opentelemetry.api.common.Value;
import io.opentelemetry.api.common.ValueType;
import io.opentelemetry.semconv.incubating.GenAiIncubatingAttributes;

/**
 * Resolves the Langfuse trace input and output from the message attributes of the GenAI semantic conventions
 * (<a href="https://opentelemetry.io/docs/specs/semconv/gen-ai/gen-ai-spans/">GenAI spans</a>), falling back to the
 * deprecated {@code gen_ai.prompt} / {@code gen_ai.completion} attributes.
 * <p>
 * The message attribute keys are declared here because {@code opentelemetry-semconv-incubating} generates no constants
 * for {@code any}-typed attributes. Quarkus LangChain4j records them as structured {@link Value} attributes, but other
 * instrumentations record the same keys as JSON strings, so both forms are read.
 * <p>
 * Structured values are rendered with {@link Value#asString()}, which emits JSON. That conversion is deliberate:
 * Langfuse's OTLP ingestion does not decode {@code kvlistValue} payloads, so a structured value copied verbatim would
 * reach Langfuse as a stringified OTLP envelope rather than as readable messages.
 */
final class GenAiMessageAttributes {
    static final AttributeKey<Value<?>> GEN_AI_SYSTEM_INSTRUCTIONS = AttributeKey.valueKey("gen_ai.system_instructions");
    static final AttributeKey<Value<?>> GEN_AI_INPUT_MESSAGES = AttributeKey.valueKey("gen_ai.input.messages");
    static final AttributeKey<Value<?>> GEN_AI_OUTPUT_MESSAGES = AttributeKey.valueKey("gen_ai.output.messages");

    /** Same attribute names, for instrumentations that record the semconv messages as JSON strings. */
    static final AttributeKey<String> GEN_AI_INPUT_MESSAGES_STRING = AttributeKey.stringKey("gen_ai.input.messages");
    static final AttributeKey<String> GEN_AI_OUTPUT_MESSAGES_STRING = AttributeKey.stringKey("gen_ai.output.messages");

    private static final String ROLE = "role";
    private static final String PARTS = "parts";
    private static final String SYSTEM = "system";

    private GenAiMessageAttributes() {
    }

    /**
     * Resolves the Langfuse trace input, preferring {@code gen_ai.input.messages} (merged with
     * {@code gen_ai.system_instructions}) over the deprecated {@code gen_ai.prompt}.
     */
    static Optional<String> resolveInput(Attributes attributes) {
        return inputMessages(attributes)
                .map(messages -> messages.asString())
                .or(() -> Optional.ofNullable(attributes.get(GEN_AI_INPUT_MESSAGES_STRING)))
                .or(() -> Optional.ofNullable(attributes.get(GenAiIncubatingAttributes.GEN_AI_PROMPT)));
    }

    /** The chat history, with the separately recorded system instructions merged back in. */
    private static Optional<Value<?>> inputMessages(Attributes attributes) {
        Value<?> messages = attributes.get(GEN_AI_INPUT_MESSAGES);
        Value<?> systemInstructions = attributes.get(GEN_AI_SYSTEM_INSTRUCTIONS);

        if (messages == null) {
            return (systemInstructions == null)
                    ? Optional.empty()
                    : Optional.of(systemInstructionsOnly(systemInstructions));
        } else if (systemInstructions == null) {
            return Optional.of(messages);
        }

        return Optional.of(withSystemInstructions(messages, systemInstructions));
    }

    /**
     * Resolves the Langfuse trace output, preferring {@code gen_ai.output.messages} over the deprecated
     * {@code gen_ai.completion}.
     */
    static Optional<String> resolveOutput(Attributes attributes) {
        return Optional.<Value<?>> ofNullable(attributes.get(GEN_AI_OUTPUT_MESSAGES))
                .map(messages -> messages.asString())
                .or(() -> Optional.ofNullable(attributes.get(GEN_AI_OUTPUT_MESSAGES_STRING)))
                .or(() -> Optional.ofNullable(attributes.get(GenAiIncubatingAttributes.GEN_AI_COMPLETION)));
    }

    /**
     * Prepends the system instructions to the chat history as a {@code system} message. Providers that take the system
     * instructions separately from the chat history record them in their own attribute, so without this merge the trace
     * input would lose the system prompt.
     */
    private static Value<?> withSystemInstructions(Value<?> inputMessages, Value<?> systemInstructions) {
        return asMessages(inputMessages)
                .filter(messages -> !hasSystemMessage(messages))
                .<Value<?>> map(messages -> prepend(systemMessage(systemInstructions), messages))
                .orElse(inputMessages);
    }

    private static Value<?> systemInstructionsOnly(Value<?> systemInstructions) {
        return Value.of(List.of(systemMessage(systemInstructions)));
    }

    private static Value<?> systemMessage(Value<?> systemInstructions) {
        return Value.of(
                KeyValue.of(ROLE, Value.of(SYSTEM)),
                KeyValue.of(PARTS, asParts(systemInstructions)));
    }

    /**
     * The semconv records the system instructions as an array of message parts. A non-array value is wrapped so that
     * the resulting message always carries a {@code parts} array.
     */
    private static Value<?> asParts(Value<?> systemInstructions) {
        return (systemInstructions.getType() == ValueType.ARRAY)
                ? systemInstructions
                : Value.of(List.of(systemInstructions));
    }

    private static Value<?> prepend(Value<?> systemMessage, List<Value<?>> messages) {
        var merged = new ArrayList<Value<?>>(messages.size() + 1);
        merged.add(systemMessage);
        merged.addAll(messages);

        return Value.of(List.copyOf(merged));
    }

    @SuppressWarnings("unchecked")
    private static Optional<List<Value<?>>> asMessages(Value<?> inputMessages) {
        return (inputMessages.getType() == ValueType.ARRAY)
                ? Optional.of((List<Value<?>>) inputMessages.getValue())
                : Optional.empty();
    }

    /**
     * Guards against duplicating a system message. Quarkus LangChain4j never records the system instructions in both
     * places, but other instrumentations may.
     */
    private static boolean hasSystemMessage(List<Value<?>> messages) {
        return messages.stream()
                .filter(message -> message.getType() == ValueType.KEY_VALUE_LIST)
                .anyMatch(GenAiMessageAttributes::isSystemMessage);
    }

    @SuppressWarnings("unchecked")
    private static boolean isSystemMessage(Value<?> message) {
        return ((List<KeyValue>) message.getValue()).stream()
                .filter(field -> ROLE.equals(field.getKey()))
                .anyMatch(field -> Value.of(SYSTEM).equals(field.getValue()));
    }
}
