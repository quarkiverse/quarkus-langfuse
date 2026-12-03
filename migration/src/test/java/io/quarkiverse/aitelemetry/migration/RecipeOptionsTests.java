package io.quarkiverse.aitelemetry.migration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.openrewrite.maven.Assertions.pomXml;

import org.junit.jupiter.api.Test;
import org.openrewrite.config.Environment;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

/**
 * Guards the {@code -parameters} compiler flag: OpenRewrite creates a custom recipe from YAML through its constructor and
 * matches the YAML option names to the constructor parameter names. Without the flag every option arrives as {@code null}
 * and the recipe silently does nothing.
 */
class RecipeOptionsTests implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipeFromResources("io.quarkiverse.aitelemetry.migration.MigrateMavenDependencies");
    }

    @Test
    void removeDependencyVersionPropertiesReceivesItsOptionsFromYaml() {
        var recipe = Environment.builder()
                .scanRuntimeClasspath()
                .build()
                .activateRecipes("io.quarkiverse.aitelemetry.migration.MigrateMavenDependencies");
        assertThat(recipe.getRecipeList())
                .filteredOn(RemoveDependencyVersionProperties.class::isInstance)
                .singleElement()
                .isEqualTo(new RemoveDependencyVersionProperties("io.quarkiverse.langfuse", "quarkus-langfuse*"));
    }

    @Test
    void moveBomImportLastReceivesItsOptions() {
        // Behavioral proof for the second custom recipe: with null options it would not recognize our BOM and leave it first
        rewriteRun(pomXml(
                """
                        <project>
                          <modelVersion>4.0.0</modelVersion>
                          <groupId>org.acme</groupId>
                          <artifactId>app</artifactId>
                          <version>1.0.0-SNAPSHOT</version>
                          <dependencyManagement>
                            <dependencies>
                              <dependency>
                                <groupId>io.quarkus.platform</groupId>
                                <artifactId>quarkus-bom</artifactId>
                                <version>4.0.1</version>
                                <type>pom</type>
                                <scope>import</scope>
                              </dependency>
                            </dependencies>
                          </dependencyManagement>
                          <dependencies>
                            <dependency>
                              <groupId>io.quarkiverse.langfuse</groupId>
                              <artifactId>quarkus-langfuse</artifactId>
                              <version>0.10.0</version>
                            </dependency>
                          </dependencies>
                        </project>
                        """,
                spec -> spec.after(actual -> {
                    assertThat(actual.indexOf("quarkus-bom")).isLessThan(actual.indexOf("quarkus-ai-telemetry-bom"));
                    return actual;
                })));
    }

    @Test
    void gradleRecipesReceiveTheirOptionsFromYaml() {
        var recipe = Environment.builder()
                .scanRuntimeClasspath()
                .build()
                .activateRecipes("io.quarkiverse.aitelemetry.migration.MigrateGradleDependencies");
        assertThat(recipe.getRecipeList())
                .filteredOn(RemoveGradleDependencyVersions.class::isInstance)
                .singleElement()
                .isEqualTo(new RemoveGradleDependencyVersions("io.quarkiverse.langfuse", "quarkus-langfuse*"));
        assertThat(recipe.getRecipeList())
                .filteredOn(MigrateVersionCatalog.class::isInstance)
                .singleElement()
                .isEqualTo(
                        new MigrateVersionCatalog("io.quarkiverse.langfuse", "quarkus-langfuse", "io.quarkiverse.aitelemetry",
                                "quarkus-ai-telemetry-langfuse", System.getProperty("migration.project.version")));
    }
}
