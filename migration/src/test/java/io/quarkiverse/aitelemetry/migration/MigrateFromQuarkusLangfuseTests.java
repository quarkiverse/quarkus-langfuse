package io.quarkiverse.aitelemetry.migration;

import static org.openrewrite.gradle.Assertions.buildGradle;
import static org.openrewrite.gradle.toolingapi.Assertions.withToolingApi;
import static org.openrewrite.java.Assertions.java;
import static org.openrewrite.java.Assertions.mavenProject;
import static org.openrewrite.java.Assertions.srcMainJava;
import static org.openrewrite.kotlin.Assertions.kotlin;
import static org.openrewrite.maven.Assertions.pomXml;
import static org.openrewrite.properties.Assertions.properties;
import static org.openrewrite.test.SourceSpecs.text;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.kotlin.KotlinParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

/**
 * Runs the entry-point recipe over a whole project, so it also covers how the steps compose. The default of two cycles
 * proves idempotence: the second cycle must change nothing.
 */
class MigrateFromQuarkusLangfuseTests implements RewriteTest {
    // Same Gradle as GradleDependenciesTests: the tooling API's default can't run on JDK 25
    private static final String GRADLE_VERSION = "9.9.3";

    // Surefire passes the real project version; the recipe YAML is filtered with the same value
    private static final String VERSION = System.getProperty("migration.project.version");

    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipeFromResources("io.quarkiverse.aitelemetry.migration.MigrateFromQuarkusLangfuse")
                .parser(JavaParser.fromJavaVersion().classpath(PackageStubs.classpath()))
                .parser(KotlinParser.builder().classpath(PackageStubs.classpath()))
                // The stubs only cover the old packages, so the renamed types can't be resolved after the move
                .typeValidationOptions(TypeValidation.none());
    }

    @Test
    void mavenProjectIsMigratedInOneRun() {
        rewriteRun(
                pomXml(
                        """
                                <project>
                                  <modelVersion>4.0.0</modelVersion>
                                  <groupId>org.acme</groupId>
                                  <artifactId>app</artifactId>
                                  <version>1.0.0-SNAPSHOT</version>
                                  <dependencies>
                                    <dependency>
                                      <groupId>io.quarkiverse.langfuse</groupId>
                                      <artifactId>quarkus-langfuse</artifactId>
                                      <version>0.10.0</version>
                                    </dependency>
                                  </dependencies>
                                </project>
                                """,
                        """
                                <project>
                                  <modelVersion>4.0.0</modelVersion>
                                  <groupId>org.acme</groupId>
                                  <artifactId>app</artifactId>
                                  <version>1.0.0-SNAPSHOT</version>
                                  <dependencyManagement>
                                    <dependencies>
                                      <dependency>
                                        <groupId>io.quarkiverse.aitelemetry</groupId>
                                        <artifactId>quarkus-ai-telemetry-bom</artifactId>
                                        <version>%s</version>
                                        <type>pom</type>
                                        <scope>import</scope>
                                      </dependency>
                                    </dependencies>
                                  </dependencyManagement>
                                  <dependencies>
                                    <dependency>
                                      <groupId>io.quarkiverse.aitelemetry</groupId>
                                      <artifactId>quarkus-ai-telemetry-langfuse</artifactId>
                                    </dependency>
                                  </dependencies>
                                </project>
                                """.formatted(VERSION)),
                properties(
                        """
                                quarkus.langfuse.base-url=http://localhost:3000
                                %dev.quarkus.langfuse.public-key=pk
                                """,
                        """
                                quarkus.ai-telemetry.langfuse.base-url=http://localhost:3000
                                %dev.quarkus.ai-telemetry.langfuse.public-key=pk
                                """,
                        spec -> spec.path("src/main/resources/application.properties")),
                text(
                        "QUARKUS_LANGFUSE_BASE_URL=http://localhost:3000\n",
                        "QUARKUS_AI_TELEMETRY_LANGFUSE_BASE_URL=http://localhost:3000\n",
                        spec -> spec.path(".env")),
                java(
                        """
                                package org.acme;

                                import com.langfuse.api.LangfuseApi;
                                import io.quarkiverse.langfuse.QuarkusLangfuseClient;
                                import org.eclipse.microprofile.config.inject.ConfigProperty;

                                class App {
                                    @ConfigProperty(name = "quarkus.langfuse.base-url")
                                    String url;

                                    LangfuseApi api;
                                    QuarkusLangfuseClient client;
                                }
                                """,
                        """
                                package org.acme;

                                import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApi;
                                import io.quarkiverse.aitelemetry.langfuse.QuarkusLangfuseClient;
                                import org.eclipse.microprofile.config.inject.ConfigProperty;

                                class App {
                                    @ConfigProperty(name = "quarkus.ai-telemetry.langfuse.base-url")
                                    String url;

                                    LangfuseApi api;
                                    QuarkusLangfuseClient client;
                                }
                                """,
                        spec -> spec.path("src/main/java/org/acme/App.java")));
    }

    @Test
    void gradleProjectIsMigratedInOneRun() {
        rewriteRun(
                spec -> spec.beforeRecipe(withToolingApi(GRADLE_VERSION)),
                mavenProject(
                        "app",
                        properties(
                                """
                                        quarkusPlatformVersion=4.0.1
                                        langfuseVersion=0.10.0
                                        """,
                                """
                                        quarkusPlatformVersion=4.0.1
                                        """,
                                spec -> spec.path("gradle.properties")),
                        buildGradle(
                                """
                                        plugins {
                                            id 'java'
                                        }
                                        repositories {
                                            mavenLocal()
                                            mavenCentral()
                                        }
                                        dependencies {
                                            implementation enforcedPlatform("io.quarkus.platform:quarkus-bom:${quarkusPlatformVersion}")
                                            implementation "io.quarkiverse.langfuse:quarkus-langfuse:${langfuseVersion}"
                                        }
                                        """,
                                """
                                        plugins {
                                            id 'java'
                                        }
                                        repositories {
                                            mavenLocal()
                                            mavenCentral()
                                        }
                                        dependencies {
                                            implementation enforcedPlatform("io.quarkus.platform:quarkus-bom:${quarkusPlatformVersion}")
                                            implementation "io.quarkiverse.aitelemetry:quarkus-ai-telemetry-langfuse"
                                            implementation platform("io.quarkiverse.aitelemetry:quarkus-ai-telemetry-bom:%s")
                                        }
                                        """
                                        .formatted(VERSION)),
                        properties(
                                "quarkus.langfuse.base-url=http://localhost:3000\n",
                                "quarkus.ai-telemetry.langfuse.base-url=http://localhost:3000\n",
                                spec -> spec.path("src/main/resources/application.properties")),
                        text(
                                "QUARKUS_LANGFUSE_BASE_URL=http://localhost:3000\n",
                                "QUARKUS_AI_TELEMETRY_LANGFUSE_BASE_URL=http://localhost:3000\n",
                                spec -> spec.path(".env")),
                        srcMainJava(java(
                                """
                                        package org.acme;

                                        import io.quarkiverse.langfuse.QuarkusLangfuseClient;

                                        class App {
                                            String key = "quarkus.langfuse.base-url";
                                            QuarkusLangfuseClient client;
                                        }
                                        """,
                                """
                                        package org.acme;

                                        import io.quarkiverse.aitelemetry.langfuse.QuarkusLangfuseClient;

                                        class App {
                                            String key = "quarkus.ai-telemetry.langfuse.base-url";
                                            QuarkusLangfuseClient client;
                                        }
                                        """))));
    }

    @Test
    void kotlinSourceGetsBothThePackageAndTheConfigKeyLiteral() {
        // The literal step is plain text replacement and runs after the package step, which needs Java/Kotlin type information
        rewriteRun(kotlin(
                """
                        package org.acme

                        import io.quarkiverse.langfuse.LangfuseOperations

                        class KApp(val operations: LangfuseOperations) {
                            val key = "quarkus.langfuse.base-url"
                        }
                        """,
                """
                        package org.acme

                        import io.quarkiverse.aitelemetry.langfuse.LangfuseOperations

                        class KApp(val operations: LangfuseOperations) {
                            val key = "quarkus.ai-telemetry.langfuse.base-url"
                        }
                        """,
                spec -> spec.path("src/main/kotlin/org/acme/KApp.kt")));
    }
}
