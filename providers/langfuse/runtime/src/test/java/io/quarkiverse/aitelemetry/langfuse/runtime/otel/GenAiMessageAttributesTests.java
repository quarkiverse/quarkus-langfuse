package io.quarkiverse.aitelemetry.langfuse.runtime.otel;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.common.KeyValue;
import io.opentelemetry.api.common.Value;
import io.opentelemetry.semconv.incubating.GenAiIncubatingAttributes;

class GenAiMessageAttributesTests {
    @Test
    void inputMessagesAreRenderedAsJson() {
        var attributes = Attributes.builder()
                .put(GenAiMessageAttributes.GEN_AI_INPUT_MESSAGES, userMessages("What is Quarkus?"))
                .build();

        assertThat(GenAiMessageAttributes.resolveInput(attributes))
                .hasValue("""
                        [{"role":"user","parts":[{"type":"text","content":"What is Quarkus?"}]}]""");
    }

    @Test
    void systemInstructionsArePrependedToInputMessages() {
        var attributes = Attributes.builder()
                .put(GenAiMessageAttributes.GEN_AI_INPUT_MESSAGES, userMessages("What is Quarkus?"))
                .put(GenAiMessageAttributes.GEN_AI_SYSTEM_INSTRUCTIONS, Value.of(List.of(textPart("Be concise."))))
                .build();

        assertThat(GenAiMessageAttributes.resolveInput(attributes))
                .hasValue("""
                        [{"role":"system","parts":[{"type":"text","content":"Be concise."}]},\
                        {"role":"user","parts":[{"type":"text","content":"What is Quarkus?"}]}]""");
    }

    @Test
    void systemInstructionsAloneBecomeASystemMessage() {
        var attributes = Attributes.builder()
                .put(GenAiMessageAttributes.GEN_AI_SYSTEM_INSTRUCTIONS, Value.of(List.of(textPart("Be concise."))))
                .build();

        assertThat(GenAiMessageAttributes.resolveInput(attributes))
                .hasValue("""
                        [{"role":"system","parts":[{"type":"text","content":"Be concise."}]}]""");
    }

    @Test
    void systemInstructionsAreNotPrependedWhenInputMessagesAlreadyHaveASystemMessage() {
        var inputMessages = Value.of(List.of(
                message("system", "Already here."),
                message("user", "What is Quarkus?")));

        var attributes = Attributes.builder()
                .put(GenAiMessageAttributes.GEN_AI_INPUT_MESSAGES, inputMessages)
                .put(GenAiMessageAttributes.GEN_AI_SYSTEM_INSTRUCTIONS, Value.of(List.of(textPart("Be concise."))))
                .build();

        assertThat(GenAiMessageAttributes.resolveInput(attributes))
                .hasValue("""
                        [{"role":"system","parts":[{"type":"text","content":"Already here."}]},\
                        {"role":"user","parts":[{"type":"text","content":"What is Quarkus?"}]}]""");
    }

    @Test
    void outputMessagesAreRenderedAsJson() {
        var attributes = Attributes.builder()
                .put(GenAiMessageAttributes.GEN_AI_OUTPUT_MESSAGES, message("assistant", "Quarkus is a Java framework."))
                .build();

        assertThat(GenAiMessageAttributes.resolveOutput(attributes))
                .hasValue("""
                        {"role":"assistant","parts":[{"type":"text","content":"Quarkus is a Java framework."}]}""");
    }

    @Test
    void stringValuedMessageAttributesAreCopiedVerbatim() {
        var input = """
                [{"role":"user","parts":[{"type":"text","content":"Hello"}]}]""";
        var output = """
                [{"role":"assistant","parts":[{"type":"text","content":"Hi"}]}]""";

        var attributes = Attributes.builder()
                .put(GenAiMessageAttributes.GEN_AI_INPUT_MESSAGES_STRING, input)
                .put(GenAiMessageAttributes.GEN_AI_OUTPUT_MESSAGES_STRING, output)
                .build();

        assertThat(GenAiMessageAttributes.resolveInput(attributes)).hasValue(input);
        assertThat(GenAiMessageAttributes.resolveOutput(attributes)).hasValue(output);
    }

    @Test
    void legacyAttributesAreUsedAsAFallback() {
        var attributes = Attributes.builder()
                .put(GenAiIncubatingAttributes.GEN_AI_PROMPT, "What is Quarkus?")
                .put(GenAiIncubatingAttributes.GEN_AI_COMPLETION, "Quarkus is a Java framework.")
                .build();

        assertThat(GenAiMessageAttributes.resolveInput(attributes)).hasValue("What is Quarkus?");
        assertThat(GenAiMessageAttributes.resolveOutput(attributes)).hasValue("Quarkus is a Java framework.");
    }

    @Test
    void legacyAttributesAreResolvedIndependently() {
        var promptOnly = Attributes.builder()
                .put(GenAiIncubatingAttributes.GEN_AI_PROMPT, "What is Quarkus?")
                .build();

        var completionOnly = Attributes.builder()
                .put(GenAiIncubatingAttributes.GEN_AI_COMPLETION, "Quarkus is a Java framework.")
                .build();

        assertThat(GenAiMessageAttributes.resolveInput(promptOnly)).hasValue("What is Quarkus?");
        assertThat(GenAiMessageAttributes.resolveOutput(promptOnly)).isEmpty();
        assertThat(GenAiMessageAttributes.resolveInput(completionOnly)).isEmpty();
        assertThat(GenAiMessageAttributes.resolveOutput(completionOnly)).hasValue("Quarkus is a Java framework.");
    }

    @Test
    void messageAttributesWinOverLegacyAttributes() {
        var attributes = Attributes.builder()
                .put(GenAiMessageAttributes.GEN_AI_INPUT_MESSAGES, userMessages("What is Quarkus?"))
                .put(GenAiMessageAttributes.GEN_AI_OUTPUT_MESSAGES, message("assistant", "Quarkus is a Java framework."))
                .put(GenAiIncubatingAttributes.GEN_AI_PROMPT, "legacy prompt")
                .put(GenAiIncubatingAttributes.GEN_AI_COMPLETION, "legacy completion")
                .build();

        assertThat(GenAiMessageAttributes.resolveInput(attributes))
                .hasValue("""
                        [{"role":"user","parts":[{"type":"text","content":"What is Quarkus?"}]}]""");
        assertThat(GenAiMessageAttributes.resolveOutput(attributes))
                .hasValue("""
                        {"role":"assistant","parts":[{"type":"text","content":"Quarkus is a Java framework."}]}""");
    }

    @Test
    void spanWithoutGenAiAttributesResolvesToNothing() {
        var attributes = Attributes.builder()
                .put("http.request.method", "GET")
                .build();

        assertThat(GenAiMessageAttributes.resolveInput(attributes)).isEmpty();
        assertThat(GenAiMessageAttributes.resolveOutput(attributes)).isEmpty();
    }

    private static Value<?> userMessages(String text) {
        return Value.of(List.of(message("user", text)));
    }

    private static Value<?> message(String role, String text) {
        return Value.of(
                KeyValue.of("role", Value.of(role)),
                KeyValue.of("parts", Value.of(List.of(textPart(text)))));
    }

    private static Value<?> textPart(String text) {
        return Value.of(
                KeyValue.of("type", Value.of("text")),
                KeyValue.of("content", Value.of(text)));
    }
}
