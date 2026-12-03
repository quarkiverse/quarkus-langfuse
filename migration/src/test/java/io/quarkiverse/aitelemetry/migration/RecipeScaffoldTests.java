package io.quarkiverse.aitelemetry.migration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.openrewrite.Recipe;
import org.openrewrite.config.Environment;

class RecipeScaffoldTests {
    private static final String RECIPE_NAME = "io.quarkiverse.aitelemetry.migration.MigrateFromQuarkusLangfuse";

    @Test
    void entryPointRecipeIsDiscoverableFromTheClasspath() {
        assertThat(activateEntryPoint().getName()).isEqualTo(RECIPE_NAME);
    }

    @Test
    void projectVersionIsFilledInIntoTheRecipeYaml() {
        // Surefire passes the real project version, so this also fails if resource filtering stops working
        assertThat(activateEntryPoint().getDescription())
                .contains(System.getProperty("migration.project.version"))
                .doesNotContain("@project.version@");
    }

    private static Recipe activateEntryPoint() {
        return Environment.builder()
                .scanRuntimeClasspath()
                .build()
                .activateRecipes(RECIPE_NAME);
    }
}
