package io.quarkiverse.aitelemetry.migration;

import static org.openrewrite.gradle.Assertions.buildGradle;
import static org.openrewrite.gradle.Assertions.buildGradleKts;
import static org.openrewrite.gradle.Assertions.settingsGradle;
import static org.openrewrite.gradle.toolingapi.Assertions.withToolingApi;
import static org.openrewrite.java.Assertions.java;
import static org.openrewrite.java.Assertions.mavenProject;
import static org.openrewrite.java.Assertions.srcMainJava;
import static org.openrewrite.properties.Assertions.properties;
import static org.openrewrite.toml.Assertions.toml;

import org.junit.jupiter.api.Test;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.SourceSpecs;

/**
 * Gradle is clean after one run: BOM only where the extension is used, no leftover version, variable or property,
 * and version catalogs are migrated in place. The default two cycles prove a second run changes nothing: only the
 * first cycle may change anything.
 */
class GradleDependenciesTests implements RewriteTest {

    // The tooling API's default distribution is Gradle 8.14.5, which doesn't support running on JDK 25 (Gradle supports it from 9.1.0:
    // https://docs.gradle.org/current/userguide/compatibility.html): its embedded Kotlin compiler can't parse "25.0.5.1", so the
    // Kotlin DSL tests fail on the JDK 25 CI build. This version works on JDK 21 and 25.
    private static final String GRADLE_VERSION = "9.9.3";

    // Surefire passes the real project version; the recipe YAML is filtered with the same value
    private static final String VERSION = System.getProperty("migration.project.version");
    private static final String BOM = "io.quarkiverse.aitelemetry:quarkus-ai-telemetry-bom:" + VERSION;
    private static final String NEW = "io.quarkiverse.aitelemetry:quarkus-ai-telemetry-langfuse";

    @Override
    public void defaults(RecipeSpec spec) {
        spec.beforeRecipe(withToolingApi(GRADLE_VERSION))
                .recipeFromResources("io.quarkiverse.aitelemetry.migration.MigrateGradleDependencies")
                .expectedCyclesThatMakeChanges(1);
    }

    private static SourceSpecs app(SourceSpecs... specs) {
        var all = new SourceSpecs[specs.length + 1];
        all[0] = srcMainJava(java("package org.acme; class App {}"));
        System.arraycopy(specs, 0, all, 1, specs.length);
        return mavenProject("app", all);
    }

    @Test
    void groovyGStringAndGradleProperties() {
        rewriteRun(
                app(
                        properties(
                                """
                                        # Quarkus
                                        quarkusPlatformVersion=4.0.1
                                        otherVersion=1.0

                                        # Langfuse extension
                                        langfuseVersion=0.10.0
                                        """,
                                """
                                        # Quarkus
                                        quarkusPlatformVersion=4.0.1
                                        otherVersion=1.0
                                        """,
                                s -> s.path("gradle.properties")),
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
                                            implementation "%s"
                                            implementation platform("%s")
                                        }
                                        """
                                        .formatted(NEW, BOM))));
    }

    @Test
    void groovyDef() {
        rewriteRun(
                app(buildGradle(
                        """
                                plugins {
                                    id 'java'
                                }
                                repositories {
                                    mavenLocal()
                                    mavenCentral()
                                }
                                def langfuseVersion = '0.10.0'
                                dependencies {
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
                                    implementation "%s"
                                    implementation platform("%s")
                                }
                                """.formatted(NEW, BOM))));
    }

    @Test
    void groovyExtBlockKeepsOtherEntries() {
        rewriteRun(
                app(buildGradle(
                        """
                                plugins {
                                    id 'java'
                                }
                                repositories {
                                    mavenLocal()
                                    mavenCentral()
                                }
                                ext {
                                    langfuseVersion = '0.10.0'
                                    otherVersion = '1.0'
                                }
                                dependencies {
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
                                ext {
                                    otherVersion = '1.0'
                                }
                                dependencies {
                                    implementation "%s"
                                    implementation platform("%s")
                                }
                                """.formatted(NEW, BOM))));
    }

    @Test
    void groovySharedVariableIsKeptAndUpdated() {
        rewriteRun(
                app(buildGradle(
                        """
                                plugins {
                                    id 'java'
                                }
                                repositories {
                                    mavenLocal()
                                    mavenCentral()
                                }
                                def langfuseVersion = '0.10.0'
                                println "Using ${langfuseVersion}"
                                dependencies {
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
                                def langfuseVersion = '%3$s'
                                println "Using ${langfuseVersion}"
                                dependencies {
                                    implementation "%s"
                                    implementation platform("%s")
                                }
                                """.formatted(NEW, BOM, VERSION))));
    }

    @Test
    void kotlinVal() {
        rewriteRun(
                app(buildGradleKts(
                        """
                                plugins {
                                    java
                                }
                                repositories {
                                    mavenLocal()
                                    mavenCentral()
                                }
                                val langfuseVersion = "0.10.0"
                                dependencies {
                                    implementation("io.quarkiverse.langfuse:quarkus-langfuse:$langfuseVersion")
                                }
                                """,
                        """
                                plugins {
                                    java
                                }
                                repositories {
                                    mavenLocal()
                                    mavenCentral()
                                }
                                dependencies {
                                    implementation("%s")
                                    implementation(platform("%s"))
                                }
                                """.formatted(NEW, BOM))));
    }

    @Test
    void kotlinByProjectAndGradleProperties() {
        rewriteRun(
                app(
                        properties(
                                """
                                        # Versions
                                        langfuseVersion=0.10.0
                                        otherVersion=1.0
                                        """,
                                """
                                        # Versions
                                        otherVersion=1.0
                                        """,
                                s -> s.path("gradle.properties")),
                        buildGradleKts(
                                """
                                        plugins {
                                            java
                                        }
                                        repositories {
                                            mavenLocal()
                                            mavenCentral()
                                        }
                                        val langfuseVersion: String by project
                                        dependencies {
                                            implementation("io.quarkiverse.langfuse:quarkus-langfuse:${langfuseVersion}")
                                        }
                                        """,
                                """
                                        plugins {
                                            java
                                        }
                                        repositories {
                                            mavenLocal()
                                            mavenCentral()
                                        }
                                        dependencies {
                                            implementation("%s")
                                            implementation(platform("%s"))
                                        }
                                        """.formatted(NEW, BOM))));
    }

    @Test
    void bomOnlyInProjectThatUsesTheExtension() {
        rewriteRun(
                settingsGradle("""
                        rootProject.name = 'root'
                        include 'app', 'other'
                        """),
                buildGradle(""),
                app(buildGradle(
                        """
                                plugins {
                                    id 'java'
                                }
                                repositories {
                                    mavenLocal()
                                    mavenCentral()
                                }
                                dependencies {
                                    implementation 'io.quarkiverse.langfuse:quarkus-langfuse:0.10.0'
                                    testImplementation 'io.quarkiverse.langfuse:quarkus-langfuse-deployment:0.10.0'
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
                                    implementation platform("%s")
                                    implementation '%s'
                                    testImplementation '%s-deployment'
                                }
                                """.formatted(BOM, NEW, NEW))),
                mavenProject("other",
                        srcMainJava(java("package org.acme; class Other {}")),
                        buildGradle("""
                                plugins {
                                    id 'java'
                                }
                                repositories {
                                    mavenLocal()
                                    mavenCentral()
                                }
                                dependencies {
                                    implementation 'org.slf4j:slf4j-api:2.0.17'
                                }
                                """)));
    }

    @Test
    void rootExtUsedBySubproject() {
        rewriteRun(
                settingsGradle("""
                        rootProject.name = 'root'
                        include 'app'
                        """),
                buildGradle(
                        """
                                ext {
                                    langfuseVersion = '0.10.0'
                                    otherVersion = '1.0'
                                }
                                """,
                        """
                                ext {
                                    otherVersion = '1.0'
                                }
                                """),
                app(buildGradle(
                        """
                                plugins {
                                    id 'java'
                                }
                                repositories {
                                    mavenLocal()
                                    mavenCentral()
                                }
                                dependencies {
                                    implementation "io.quarkiverse.langfuse:quarkus-langfuse:${rootProject.langfuseVersion}"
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
                                    implementation "%s"
                                    implementation platform("%s")
                                }
                                """.formatted(NEW, BOM))));
    }

    @Test
    void subprojectsBlockKeepsAnExplicitVersion() {
        rewriteRun(
                settingsGradle("""
                        rootProject.name = 'root'
                        include 'app'
                        """),
                buildGradle(
                        """
                                subprojects {
                                    apply plugin: 'java'
                                    repositories {
                                        mavenLocal()
                                        mavenCentral()
                                    }
                                    dependencies {
                                        implementation 'io.quarkiverse.langfuse:quarkus-langfuse:0.10.0'
                                    }
                                }
                                """,
                        """
                                subprojects {
                                    apply plugin: 'java'
                                    repositories {
                                        mavenLocal()
                                        mavenCentral()
                                    }
                                    dependencies {
                                        implementation '%s:%2$s'
                                    }
                                }
                                """.formatted(NEW, VERSION)),
                app(buildGradle("")));
    }

    @Test
    void catalogIsMigratedInPlace() {
        rewriteRun(
                toml(
                        """
                                [versions]
                                langfuse = "0.10.0"
                                slf4j = "2.0.17"

                                [libraries]
                                quarkus-langfuse = { module = "io.quarkiverse.langfuse:quarkus-langfuse", version.ref = "langfuse" }
                                langfuse-deployment = "io.quarkiverse.langfuse:quarkus-langfuse-deployment:0.10.0"
                                slf4j = { group = "org.slf4j", name = "slf4j-api", version.ref = "slf4j" }
                                """,
                        """
                                [versions]
                                langfuse = "%3$s"
                                slf4j = "2.0.17"

                                [libraries]
                                quarkus-langfuse = { module = "%s", version.ref = "langfuse" }
                                langfuse-deployment = "%s-deployment:%3$s"
                                slf4j = { group = "org.slf4j", name = "slf4j-api", version.ref = "slf4j" }
                                """.formatted(NEW, NEW, VERSION),
                        s -> s.path("gradle/libs.versions.toml")),
                settingsGradle("""
                        rootProject.name = 'root'
                        include 'app'
                        """),
                buildGradle(""),
                app(buildGradle("""
                        plugins {
                            id 'java'
                        }
                        repositories {
                            mavenLocal()
                            mavenCentral()
                        }
                        dependencies {
                            implementation libs.quarkus.langfuse
                            implementation libs.slf4j
                        }
                        """)));
    }

    @Test
    void catalogVersionKeySharedWithAnotherLibraryIsLeftAlone() {
        rewriteRun(
                toml(
                        """
                                [versions]
                                langfuse = "0.10.0"

                                [libraries]
                                quarkus-langfuse = { group = "io.quarkiverse.langfuse", name = "quarkus-langfuse", version.ref = "langfuse" }
                                langfuse-java = { module = "com.langfuse:langfuse-java", version.ref = "langfuse" }

                                [libraries.langfuse-deployment]
                                module = "io.quarkiverse.langfuse:quarkus-langfuse-deployment"
                                version = { ref = "langfuse" }
                                """,
                        """
                                [versions]
                                langfuse = "0.10.0"

                                [libraries]
                                quarkus-langfuse = { group = "io.quarkiverse.aitelemetry", name = "quarkus-ai-telemetry-langfuse", version = "%2$s" }
                                langfuse-java = { module = "com.langfuse:langfuse-java", version.ref = "langfuse" }

                                [libraries.langfuse-deployment]
                                module = "%s-deployment"
                                version = "%2$s"
                                """
                                .formatted(NEW, VERSION),
                        s -> s.path("gradle/libs.versions.toml")));
    }

    @Test
    void projectWithoutQuarkusLangfuseIsUntouched() {
        rewriteRun(
                spec -> spec.expectedCyclesThatMakeChanges(0),
                app(
                        properties(
                                """
                                        otherVersion=1.0
                                        """,
                                s -> s.path("gradle.properties")),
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
                                            implementation 'org.slf4j:slf4j-api:2.0.17'
                                        }
                                        """)));
    }

    @Test
    void alreadyMigratedProjectIsUntouchedSoASecondRunChangesNothing() {
        rewriteRun(
                spec -> spec.expectedCyclesThatMakeChanges(0),
                app(buildGradle(
                        """
                                plugins {
                                    id 'java'
                                }
                                repositories {
                                    mavenLocal()
                                    mavenCentral()
                                }
                                dependencies {
                                    implementation platform("%s")
                                    implementation "%s"
                                }
                                """.formatted(BOM, NEW))));
    }

    @Test
    void migratedCatalogIsUntouchedSoASecondRunChangesNothing() {
        rewriteRun(
                spec -> spec.expectedCyclesThatMakeChanges(0),
                toml(
                        """
                                [versions]
                                langfuse = "%2$s"

                                [libraries]
                                quarkus-langfuse = { module = "%1$s", version.ref = "langfuse" }
                                """.formatted(NEW, VERSION),
                        s -> s.path("gradle/libs.versions.toml")));
    }
}
