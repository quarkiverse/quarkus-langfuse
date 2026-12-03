package io.quarkiverse.aitelemetry.migration;

import static org.openrewrite.java.Assertions.java;
import static org.openrewrite.kotlin.Assertions.kotlin;

import org.junit.jupiter.api.Test;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class JavaStringLiteralsTests implements RewriteTest {
    private static final String RECIPE = "io.quarkiverse.aitelemetry.migration.MigrateConfigKeyLiterals";

    @Override
    public void defaults(RecipeSpec spec) {
        // The default of 2 cycles also proves idempotence: the second cycle must change nothing
        spec.recipeFromResources(RECIPE)
                // The tests only look at the text of the literals, so the annotations and config classes are left unresolved
                .typeValidationOptions(TypeValidation.none());
    }

    @Test
    void configPropertyAndDefaultValueReference() {
        rewriteRun(java(
                """
                        package org.acme;

                        import org.eclipse.microprofile.config.inject.ConfigProperty;

                        class Settings {
                            @ConfigProperty(name = "quarkus.langfuse.base-url")
                            String url;

                            @ConfigProperty(name = "quarkus.langfuse.public-key", defaultValue = "${quarkus.langfuse.base-url}")
                            String publicKey;
                        }
                        """,
                """
                        package org.acme;

                        import org.eclipse.microprofile.config.inject.ConfigProperty;

                        class Settings {
                            @ConfigProperty(name = "quarkus.ai-telemetry.langfuse.base-url")
                            String url;

                            @ConfigProperty(name = "quarkus.ai-telemetry.langfuse.public-key", defaultValue = "${quarkus.ai-telemetry.langfuse.base-url}")
                            String publicKey;
                        }
                        """,
                spec -> spec.path("src/main/java/org/acme/Settings.java")));
    }

    @Test
    void configMappingPrefixHasNoTrailingDot() {
        rewriteRun(java(
                """
                        package org.acme;

                        import io.smallrye.config.ConfigMapping;

                        @ConfigMapping(prefix = "quarkus.langfuse")
                        interface LangfuseSettings {
                        }
                        """,
                """
                        package org.acme;

                        import io.smallrye.config.ConfigMapping;

                        @ConfigMapping(prefix = "quarkus.ai-telemetry.langfuse")
                        interface LangfuseSettings {
                        }
                        """,
                spec -> spec.path("src/main/java/org/acme/LangfuseSettings.java")));
    }

    @Test
    void testProfileOverridesMap() {
        rewriteRun(java(
                """
                        package org.acme;

                        import java.util.Map;

                        import io.quarkus.test.junit.QuarkusTestProfile;

                        class Profile implements QuarkusTestProfile {
                            @Override
                            public Map<String, String> getConfigOverrides() {
                                return Map.of("quarkus.langfuse.secret-key", "x", "quarkus.langfuse.devservices.enabled", "false");
                            }
                        }
                        """,
                """
                        package org.acme;

                        import java.util.Map;

                        import io.quarkus.test.junit.QuarkusTestProfile;

                        class Profile implements QuarkusTestProfile {
                            @Override
                            public Map<String, String> getConfigOverrides() {
                                return Map.of("quarkus.ai-telemetry.langfuse.secret-key", "x", "quarkus.ai-telemetry.langfuse.devservices.enabled", "false");
                            }
                        }
                        """,
                spec -> spec.path("src/test/java/org/acme/Profile.java")));
    }

    @Test
    void configProviderAndSystemProperty() {
        rewriteRun(java(
                """
                        package org.acme;

                        import org.eclipse.microprofile.config.ConfigProvider;

                        class Lookup {
                            String fromConfig() {
                                return ConfigProvider.getConfig().getValue("quarkus.langfuse.base-url", String.class);
                            }

                            String fromSystem() {
                                return System.getProperty("quarkus.langfuse.base-url");
                            }

                            String message() {
                                return "Set \\"quarkus.langfuse.base-url\\" first";
                            }
                        }
                        """,
                """
                        package org.acme;

                        import org.eclipse.microprofile.config.ConfigProvider;

                        class Lookup {
                            String fromConfig() {
                                return ConfigProvider.getConfig().getValue("quarkus.ai-telemetry.langfuse.base-url", String.class);
                            }

                            String fromSystem() {
                                return System.getProperty("quarkus.ai-telemetry.langfuse.base-url");
                            }

                            String message() {
                                return "Set \\"quarkus.ai-telemetry.langfuse.base-url\\" first";
                            }
                        }
                        """,
                spec -> spec.path("src/main/java/org/acme/Lookup.java")));
    }

    @Test
    void javaTextBlockIsAKnownMiss() {
        // Pins the current behavior: a key in the middle of a text block's line isn't preceded by a quote or a "{"
        rewriteRun(java(
                """
                        package org.acme;

                        class Block {
                            String properties = \"""
                                    quarkus.langfuse.base-url=x
                                    \""";
                        }
                        """,
                spec -> spec.path("src/test/java/org/acme/Block.java")));
    }

    @Test
    void keysSplitByConcatenationOrInTheMiddleOfTextAreKnownMisses() {
        rewriteRun(java(
                """
                        package org.acme;

                        class Misses {
                            String split = "quarkus." + "langfuse.base-url";
                            String middle = "key quarkus.langfuse.base-url";
                            String env = "QUARKUS_LANGFUSE_BASE_URL";
                        }
                        """,
                spec -> spec.path("src/main/java/org/acme/Misses.java")));
    }

    @Test
    void prefixLiteralJoinedWithTheRestOfTheKeyIsRewrittenOnItsOwn() {
        // The leading literal is a complete prefix, so it moves and the key still resolves after the concatenation
        rewriteRun(java(
                """
                        package org.acme;

                        class Joined {
                            String joined = "quarkus.langfuse" + ".base-url";
                        }
                        """,
                """
                        package org.acme;

                        class Joined {
                            String joined = "quarkus.ai-telemetry.langfuse" + ".base-url";
                        }
                        """,
                spec -> spec.path("src/main/java/org/acme/Joined.java")));
    }

    @Test
    void lookAlikesAndOtherKeysStayUntouched() {
        rewriteRun(java(
                """
                        package org.acme;

                        class LookAlikes {
                            String mine = "my.quarkus.langfuse.x";
                            String other = "quarkus.langfuse-other";
                            String otherPrefix = "quarkus.langfuseX.y";
                            String langchain4j = "quarkus.langchain4j.openai.api-key";
                            String prose = "Langfuse is configured under quarkus";
                            String alreadyMigrated = "quarkus.ai-telemetry.langfuse.base-url";
                            String alreadyMigratedReference = "${quarkus.ai-telemetry.langfuse.base-url}";
                        }
                        """,
                spec -> spec.path("src/main/java/org/acme/LookAlikes.java")));
    }

    @Test
    void kotlinStringsTemplatesAndRawStrings() {
        rewriteRun(kotlin(
                """
                        package org.acme

                        import org.eclipse.microprofile.config.inject.ConfigProperty

                        class KSettings {
                            @ConfigProperty(name = "quarkus.langfuse.base-url")
                            lateinit var url: String

                            val reference = "\\${quarkus.langfuse.base-url}"
                            val overrides = mapOf("quarkus.langfuse.secret-key" to "x")
                            val raw = \"""quarkus.langfuse.base-url\"""
                            val mine = "my.quarkus.langfuse.x"
                            val migrated = "quarkus.ai-telemetry.langfuse.base-url"
                        }
                        """,
                """
                        package org.acme

                        import org.eclipse.microprofile.config.inject.ConfigProperty

                        class KSettings {
                            @ConfigProperty(name = "quarkus.ai-telemetry.langfuse.base-url")
                            lateinit var url: String

                            val reference = "\\${quarkus.ai-telemetry.langfuse.base-url}"
                            val overrides = mapOf("quarkus.ai-telemetry.langfuse.secret-key" to "x")
                            val raw = \"""quarkus.ai-telemetry.langfuse.base-url\"""
                            val mine = "my.quarkus.langfuse.x"
                            val migrated = "quarkus.ai-telemetry.langfuse.base-url"
                        }
                        """,
                spec -> spec.path("src/main/kotlin/org/acme/KSettings.kt")));
    }
}
