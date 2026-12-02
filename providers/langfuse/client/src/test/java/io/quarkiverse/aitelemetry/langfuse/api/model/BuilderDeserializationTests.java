package io.quarkiverse.aitelemetry.langfuse.api.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

/**
 * Guards the {@code @JsonProperty} binding on generated builder methods.
 *
 * <p>
 * Generated models are deserialized through their {@code Builder} with {@code @JsonPOJOBuilder(withPrefix = "")}, so
 * Jackson matches each wire key against the builder <em>method name</em>. Whenever the Java identifier differs from the
 * property name - a reserved word escaped to {@code _public}, a {@code snake_case} key camelized, or a capitalized key
 * lowercased - the value is silently dropped unless the builder method is bound back to the original name.
 */
class BuilderDeserializationTests {

    private final JsonMapper objectMapper = new JsonMapper();

    @Test
    @DisplayName("a reserved-word key deserializes into its escaped accessor")
    void deserializesReservedWordKey() throws Exception {
        var observation = objectMapper.readValue("""
                {"id":"obs-1","public":true}""", ObservationV2.class);

        assertThat(observation)
                .returns("obs-1", ObservationV2::getId)
                .returns(true, ObservationV2::getPublic);
    }

    @Test
    @DisplayName("snake_case keys deserialize into their camelized accessors")
    void deserializesSnakeCaseKeys() throws Exception {
        var config = objectMapper.readValue("""
                {"row_limit":25,"show_value_labels":true}""", UnstableDashboardWidgetChartConfig.class);

        assertThat(config)
                .returns(25, UnstableDashboardWidgetChartConfig::getRowLimit)
                .returns(true, UnstableDashboardWidgetChartConfig::getShowValueLabels);
    }

    @Test
    @DisplayName("a capitalized key deserializes into its lowercased accessor")
    void deserializesCapitalizedKey() throws Exception {
        var response = objectMapper.readValue("""
                {"Resources":[{"id":"user-1"}]}""", ScimUsersListResponse.class);

        assertThat(response.getResources())
                .hasSize(1)
                .first()
                .returns("user-1", ScimUser::getId);
    }

    @Test
    @DisplayName("a reserved-word key survives a full round trip")
    void roundTripsReservedWordKey() throws Exception {
        var observation = ObservationV2.builder()
                .id("obs-1")
                ._public(true)
                .build();

        var json = objectMapper.writeValueAsString(observation);

        assertThat(objectMapper.readTree(json).get("public").asBoolean()).isTrue();
        assertThat(objectMapper.readValue(json, ObservationV2.class).getPublic()).isTrue();
    }
}
