package io.quarkiverse.aitelemetry.langfuse.api.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

/**
 * Guards the {@code nameMappings} openapi-generator configuration in {@code pom.xml}.
 *
 * <p>
 * Langfuse 4.87.0+ declares {@code DecisionModelBooleanCriteria} with properties named literally
 * {@code true} and {@code false}. Those are Java literals, so openapi-generator emits uncompilable
 * identifiers for them. The build maps them to {@code whenTrue} / {@code whenFalse}, which has to
 * change the Java identifiers only - the wire format must keep the original keys, because they are
 * the real API contract.
 */
class ReservedWordPropertyNamesTests {

    private static final String JSON = """
            {"true":{"description":"when it holds"},"false":{"description":"when it does not"}}""";

    private final JsonMapper objectMapper = new JsonMapper();

    @Test
    @DisplayName("the mapped accessors serialize back to the original true and false wire keys")
    void serializesToReservedWireKeys() throws Exception {
        var criteria = DecisionModelBooleanCriteria.builder()
                .whenTrue(criterion("when it holds"))
                .whenFalse(criterion("when it does not"))
                .build();

        assertThat(objectMapper.readTree(objectMapper.writeValueAsString(criteria)))
                .isEqualTo(objectMapper.readTree(JSON));
    }

    @Test
    @DisplayName("payloads using the original true and false keys deserialize into the mapped accessors")
    void deserializesFromReservedWireKeys() throws Exception {
        var criteria = objectMapper.readValue(JSON, DecisionModelBooleanCriteria.class);

        assertThat(criteria.getWhenTrue())
                .isNotNull()
                .extracting(c -> c.getDescription().getActualInstance())
                .isEqualTo("when it holds");

        assertThat(criteria.getWhenFalse())
                .isNotNull()
                .extracting(c -> c.getDescription().getActualInstance())
                .isEqualTo("when it does not");
    }

    @Test
    @DisplayName("the generated constants keep the original reserved property names")
    void constantsKeepOriginalNames() {
        assertThat(DecisionModelBooleanCriteria.JSON_PROPERTY_WHEN_TRUE).isEqualTo("true");
        assertThat(DecisionModelBooleanCriteria.JSON_PROPERTY_WHEN_FALSE).isEqualTo("false");
    }

    private static DecisionModelBooleanCriterion criterion(String description) {
        return DecisionModelBooleanCriterion.builder()
                .description(new DecisionModelEntry(description))
                .build();
    }
}
