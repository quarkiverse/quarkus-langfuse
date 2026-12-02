package io.quarkiverse.aitelemetry.langfuse.runtime.jackson;

import io.quarkiverse.aitelemetry.langfuse.api.model.ChatMessage;
import io.quarkiverse.aitelemetry.langfuse.api.model.ChatMessageWithPlaceholders;
import io.quarkiverse.aitelemetry.langfuse.api.model.PlaceholderMessage;
import io.quarkus.jackson.JacksonMixin;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.deser.std.StdDeserializer;

/**
 * Fixes polymorphic deserialization of {@link ChatMessageWithPlaceholders}.
 *
 * <p>
 * The generated deserializer tries both {@link ChatMessage} and {@link PlaceholderMessage}.
 * With {@code FAIL_ON_UNKNOWN_PROPERTIES=false} both always succeed, so it cannot tell them
 * apart and keeps whichever matched last. This MixIn replaces the generated deserializer
 * with one that discriminates based on the {@code role} field (required in {@link ChatMessage}
 * but absent from {@link PlaceholderMessage}).
 */
@JacksonMixin(ChatMessageWithPlaceholders.class)
@JsonDeserialize(using = ChatMessageWithPlaceholdersMixin.ChatMessageWithPlaceholdersDeserializer.class)
public interface ChatMessageWithPlaceholdersMixin {

    class ChatMessageWithPlaceholdersDeserializer extends StdDeserializer<ChatMessageWithPlaceholders> {

        ChatMessageWithPlaceholdersDeserializer() {
            super(ChatMessageWithPlaceholders.class);
        }

        @Override
        public ChatMessageWithPlaceholders deserialize(JsonParser jp, DeserializationContext ctxt) throws JacksonException {
            var tree = ctxt.readTree(jp);

            return tree.has("role")
                    ? new ChatMessageWithPlaceholders(ctxt.readTreeAsValue(tree, ChatMessage.class))
                    : new ChatMessageWithPlaceholders(ctxt.readTreeAsValue(tree, PlaceholderMessage.class));
        }
    }
}
