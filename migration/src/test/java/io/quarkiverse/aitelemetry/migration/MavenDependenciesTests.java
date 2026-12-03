package io.quarkiverse.aitelemetry.migration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.openrewrite.maven.Assertions.pomXml;

import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.SourceSpec;
import org.openrewrite.test.SourceSpecs;

class MavenDependenciesTests implements RewriteTest {
    // Surefire passes the real project version; the recipe YAML is filtered with the same value
    private static final String VERSION = System.getProperty("migration.project.version");

    private static final String QUARKUS_BOM_IMPORT = """
            <dependency>
              <groupId>io.quarkus.platform</groupId>
              <artifactId>quarkus-bom</artifactId>
              <version>4.0.1</version>
              <type>pom</type>
              <scope>import</scope>
            </dependency>
            """;

    private static final String AI_TELEMETRY_BOM_IMPORT = """
            <dependency>
              <groupId>io.quarkiverse.aitelemetry</groupId>
              <artifactId>quarkus-ai-telemetry-bom</artifactId>
              <version>%s</version>
              <type>pom</type>
              <scope>import</scope>
            </dependency>
            """.formatted(VERSION);

    @Override
    public void defaults(RecipeSpec spec) {
        // One cycle is what rewrite-maven-plugin and quarkus update run, so the project must be clean after it
        spec.recipeFromResources("io.quarkiverse.aitelemetry.migration.MigrateMavenDependencies")
                .cycles(1)
                .expectedCyclesThatMakeChanges(1);
    }

    @Test
    void directDependencyWithoutDependencyManagement() {
        rewriteRun(pom(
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
                        %s
                            </dependencies>
                          </dependencyManagement>
                          <dependencies>
                            <dependency>
                              <groupId>io.quarkiverse.aitelemetry</groupId>
                              <artifactId>quarkus-ai-telemetry-langfuse</artifactId>
                            </dependency>
                          </dependencies>
                        </project>
                        """.formatted(indent(AI_TELEMETRY_BOM_IMPORT))));
    }

    @Test
    void directDependencyWithExistingQuarkusBomPutsOurBomAfterIt() {
        rewriteRun(pom(
                """
                        <project>
                          <modelVersion>4.0.0</modelVersion>
                          <groupId>org.acme</groupId>
                          <artifactId>app</artifactId>
                          <version>1.0.0-SNAPSHOT</version>
                          <dependencyManagement>
                            <dependencies>
                        %s
                            </dependencies>
                          </dependencyManagement>
                          <dependencies>
                            <dependency>
                              <groupId>io.quarkiverse.langfuse</groupId>
                              <artifactId>quarkus-langfuse</artifactId>
                              <version>0.10.0</version>
                            </dependency>
                            <dependency>
                              <groupId>io.quarkiverse.langfuse</groupId>
                              <artifactId>quarkus-langfuse-deployment</artifactId>
                              <version>0.10.0</version>
                              <scope>provided</scope>
                            </dependency>
                          </dependencies>
                        </project>
                        """.formatted(indent(QUARKUS_BOM_IMPORT)),
                """
                        <project>
                          <modelVersion>4.0.0</modelVersion>
                          <groupId>org.acme</groupId>
                          <artifactId>app</artifactId>
                          <version>1.0.0-SNAPSHOT</version>
                          <dependencyManagement>
                            <dependencies>
                        %s
                        %s
                            </dependencies>
                          </dependencyManagement>
                          <dependencies>
                            <dependency>
                              <groupId>io.quarkiverse.aitelemetry</groupId>
                              <artifactId>quarkus-ai-telemetry-langfuse</artifactId>
                            </dependency>
                            <dependency>
                              <groupId>io.quarkiverse.aitelemetry</groupId>
                              <artifactId>quarkus-ai-telemetry-langfuse-deployment</artifactId>
                              <scope>provided</scope>
                            </dependency>
                          </dependencies>
                        </project>
                        """.formatted(indent(QUARKUS_BOM_IMPORT), indent(AI_TELEMETRY_BOM_IMPORT))));
    }

    @Test
    void ourBomGoesAfterTheLastOfSeveralExistingBoms() {
        var langchain4jBomImport = QUARKUS_BOM_IMPORT.replace("quarkus-bom", "quarkus-langchain4j-bom");
        rewriteRun(pom(
                """
                        <project>
                          <modelVersion>4.0.0</modelVersion>
                          <groupId>org.acme</groupId>
                          <artifactId>app</artifactId>
                          <version>1.0.0-SNAPSHOT</version>
                          <dependencyManagement>
                            <dependencies>
                        %s
                        %s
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
                        """.formatted(indent(QUARKUS_BOM_IMPORT), indent(langchain4jBomImport)),
                """
                        <project>
                          <modelVersion>4.0.0</modelVersion>
                          <groupId>org.acme</groupId>
                          <artifactId>app</artifactId>
                          <version>1.0.0-SNAPSHOT</version>
                          <dependencyManagement>
                            <dependencies>
                        %s
                        %s
                        %s
                            </dependencies>
                          </dependencyManagement>
                          <dependencies>
                            <dependency>
                              <groupId>io.quarkiverse.aitelemetry</groupId>
                              <artifactId>quarkus-ai-telemetry-langfuse</artifactId>
                            </dependency>
                          </dependencies>
                        </project>
                        """.formatted(indent(QUARKUS_BOM_IMPORT), indent(langchain4jBomImport),
                        indent(AI_TELEMETRY_BOM_IMPORT))));
    }

    @Test
    void versionHeldInPropertyIsRemovedWithItsOnlyUser() {
        rewriteRun(pom(
                """
                        <project>
                          <modelVersion>4.0.0</modelVersion>
                          <groupId>org.acme</groupId>
                          <artifactId>app</artifactId>
                          <version>1.0.0-SNAPSHOT</version>
                          <properties>
                            <!-- Langfuse -->
                            <langfuse.version>0.10.0</langfuse.version>
                          </properties>
                          <dependencies>
                            <dependency>
                              <groupId>io.quarkiverse.langfuse</groupId>
                              <artifactId>quarkus-langfuse</artifactId>
                              <version>${langfuse.version}</version>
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
                        %s
                            </dependencies>
                          </dependencyManagement>
                          <dependencies>
                            <dependency>
                              <groupId>io.quarkiverse.aitelemetry</groupId>
                              <artifactId>quarkus-ai-telemetry-langfuse</artifactId>
                            </dependency>
                          </dependencies>
                        </project>
                        """.formatted(indent(AI_TELEMETRY_BOM_IMPORT))));
    }

    @Test
    void versionPropertyUsedElsewhereIsKept() {
        rewriteRun(pom(
                """
                        <project>
                          <modelVersion>4.0.0</modelVersion>
                          <groupId>org.acme</groupId>
                          <artifactId>app</artifactId>
                          <version>1.0.0-SNAPSHOT</version>
                          <properties>
                            <langfuse.version>0.10.0</langfuse.version>
                          </properties>
                          <dependencies>
                            <dependency>
                              <groupId>io.quarkiverse.langfuse</groupId>
                              <artifactId>quarkus-langfuse</artifactId>
                              <version>${langfuse.version}</version>
                            </dependency>
                          </dependencies>
                          <build>
                            <plugins>
                              <plugin>
                                <groupId>org.acme</groupId>
                                <artifactId>some-plugin</artifactId>
                                <version>1.0</version>
                                <configuration>
                                  <note>built with langfuse ${langfuse.version}</note>
                                </configuration>
                              </plugin>
                            </plugins>
                          </build>
                        </project>
                        """,
                """
                        <project>
                          <modelVersion>4.0.0</modelVersion>
                          <groupId>org.acme</groupId>
                          <artifactId>app</artifactId>
                          <version>1.0.0-SNAPSHOT</version>
                          <properties>
                            <langfuse.version>0.10.0</langfuse.version>
                          </properties>
                          <dependencyManagement>
                            <dependencies>
                        %s
                            </dependencies>
                          </dependencyManagement>
                          <dependencies>
                            <dependency>
                              <groupId>io.quarkiverse.aitelemetry</groupId>
                              <artifactId>quarkus-ai-telemetry-langfuse</artifactId>
                            </dependency>
                          </dependencies>
                          <build>
                            <plugins>
                              <plugin>
                                <groupId>org.acme</groupId>
                                <artifactId>some-plugin</artifactId>
                                <version>1.0</version>
                                <configuration>
                                  <note>built with langfuse ${langfuse.version}</note>
                                </configuration>
                              </plugin>
                            </plugins>
                          </build>
                        </project>
                        """.formatted(indent(AI_TELEMETRY_BOM_IMPORT))));
    }

    @Test
    void sectionCommentAboveARemovedPropertyIsKeptWhenOthersFollow() {
        rewriteRun(pom(
                """
                        <project>
                          <modelVersion>4.0.0</modelVersion>
                          <groupId>org.acme</groupId>
                          <artifactId>app</artifactId>
                          <version>1.0.0-SNAPSHOT</version>
                          <properties>
                            <!-- Extension versions -->
                            <langfuse.version>0.10.0</langfuse.version>
                            <other.version>1.0</other.version>
                          </properties>
                          <dependencies>
                            <dependency>
                              <groupId>io.quarkiverse.langfuse</groupId>
                              <artifactId>quarkus-langfuse</artifactId>
                              <version>${langfuse.version}</version>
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
                          <properties>
                            <!-- Extension versions -->
                            <other.version>1.0</other.version>
                          </properties>
                          <dependencyManagement>
                            <dependencies>
                        %s
                            </dependencies>
                          </dependencyManagement>
                          <dependencies>
                            <dependency>
                              <groupId>io.quarkiverse.aitelemetry</groupId>
                              <artifactId>quarkus-ai-telemetry-langfuse</artifactId>
                            </dependency>
                          </dependencies>
                        </project>
                        """.formatted(indent(AI_TELEMETRY_BOM_IMPORT))));
    }

    @Test
    void oldDependencyManagementEntryInTheParentIsReplacedByTheBom() {
        rewriteRun(
                pom(
                        """
                                <project>
                                  <modelVersion>4.0.0</modelVersion>
                                  <groupId>org.acme</groupId>
                                  <artifactId>parent</artifactId>
                                  <version>1.0.0-SNAPSHOT</version>
                                  <packaging>pom</packaging>
                                  <modules>
                                    <module>app</module>
                                  </modules>
                                  <properties>
                                    <quarkus-langfuse.version>0.10.0</quarkus-langfuse.version>
                                    <other.version>1.0</other.version>
                                  </properties>
                                  <dependencyManagement>
                                    <dependencies>
                                      <dependency>
                                        <groupId>io.quarkiverse.langfuse</groupId>
                                        <artifactId>quarkus-langfuse</artifactId>
                                        <version>${quarkus-langfuse.version}</version>
                                      </dependency>
                                    </dependencies>
                                  </dependencyManagement>
                                </project>
                                """,
                        """
                                <project>
                                  <modelVersion>4.0.0</modelVersion>
                                  <groupId>org.acme</groupId>
                                  <artifactId>parent</artifactId>
                                  <version>1.0.0-SNAPSHOT</version>
                                  <packaging>pom</packaging>
                                  <modules>
                                    <module>app</module>
                                  </modules>
                                  <properties>
                                    <other.version>1.0</other.version>
                                  </properties>
                                  <dependencyManagement>
                                    <dependencies>
                                %s
                                    </dependencies>
                                  </dependencyManagement>
                                </project>
                                """.formatted(indent(AI_TELEMETRY_BOM_IMPORT)),
                        spec -> spec.path("pom.xml")),
                pom(
                        """
                                <project>
                                  <modelVersion>4.0.0</modelVersion>
                                  <parent>
                                    <groupId>org.acme</groupId>
                                    <artifactId>parent</artifactId>
                                    <version>1.0.0-SNAPSHOT</version>
                                  </parent>
                                  <artifactId>app</artifactId>
                                  <dependencies>
                                    <dependency>
                                      <groupId>io.quarkiverse.langfuse</groupId>
                                      <artifactId>quarkus-langfuse</artifactId>
                                    </dependency>
                                  </dependencies>
                                </project>
                                """,
                        """
                                <project>
                                  <modelVersion>4.0.0</modelVersion>
                                  <parent>
                                    <groupId>org.acme</groupId>
                                    <artifactId>parent</artifactId>
                                    <version>1.0.0-SNAPSHOT</version>
                                  </parent>
                                  <artifactId>app</artifactId>
                                  <dependencies>
                                    <dependency>
                                      <groupId>io.quarkiverse.aitelemetry</groupId>
                                      <artifactId>quarkus-ai-telemetry-langfuse</artifactId>
                                    </dependency>
                                  </dependencies>
                                </project>
                                """,
                        spec -> spec.path("app/pom.xml")));
    }

    @Test
    void multiModuleProjectGetsTheBomOnlyInTheRootPom() {
        rewriteRun(
                pom(
                        """
                                <project>
                                  <modelVersion>4.0.0</modelVersion>
                                  <groupId>org.acme</groupId>
                                  <artifactId>parent</artifactId>
                                  <version>1.0.0-SNAPSHOT</version>
                                  <packaging>pom</packaging>
                                  <modules>
                                    <module>app</module>
                                    <module>other</module>
                                  </modules>
                                </project>
                                """,
                        """
                                <project>
                                  <modelVersion>4.0.0</modelVersion>
                                  <groupId>org.acme</groupId>
                                  <artifactId>parent</artifactId>
                                  <version>1.0.0-SNAPSHOT</version>
                                  <packaging>pom</packaging>
                                  <modules>
                                    <module>app</module>
                                    <module>other</module>
                                  </modules>
                                  <dependencyManagement>
                                    <dependencies>
                                %s
                                    </dependencies>
                                  </dependencyManagement>
                                </project>
                                """.formatted(indent(AI_TELEMETRY_BOM_IMPORT)),
                        spec -> spec.path("pom.xml")),
                pom(
                        """
                                <project>
                                  <modelVersion>4.0.0</modelVersion>
                                  <parent>
                                    <groupId>org.acme</groupId>
                                    <artifactId>parent</artifactId>
                                    <version>1.0.0-SNAPSHOT</version>
                                  </parent>
                                  <artifactId>app</artifactId>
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
                                  <parent>
                                    <groupId>org.acme</groupId>
                                    <artifactId>parent</artifactId>
                                    <version>1.0.0-SNAPSHOT</version>
                                  </parent>
                                  <artifactId>app</artifactId>
                                  <dependencies>
                                    <dependency>
                                      <groupId>io.quarkiverse.aitelemetry</groupId>
                                      <artifactId>quarkus-ai-telemetry-langfuse</artifactId>
                                    </dependency>
                                  </dependencies>
                                </project>
                                """,
                        spec -> spec.path("app/pom.xml")),
                pomXml(
                        """
                                <project>
                                  <modelVersion>4.0.0</modelVersion>
                                  <parent>
                                    <groupId>org.acme</groupId>
                                    <artifactId>parent</artifactId>
                                    <version>1.0.0-SNAPSHOT</version>
                                  </parent>
                                  <artifactId>other</artifactId>
                                </project>
                                """,
                        spec -> spec.path("other/pom.xml")));
    }

    @Test
    void propertyDefinedInTheParentAndUsedOnlyByAChildIsRemoved() {
        rewriteRun(
                pom(
                        """
                                <project>
                                  <modelVersion>4.0.0</modelVersion>
                                  <groupId>org.acme</groupId>
                                  <artifactId>parent</artifactId>
                                  <version>1.0.0-SNAPSHOT</version>
                                  <packaging>pom</packaging>
                                  <modules>
                                    <module>app</module>
                                  </modules>
                                  <properties>
                                    <langfuse.version>0.10.0</langfuse.version>
                                    <other.version>1.0</other.version>
                                  </properties>
                                </project>
                                """,
                        """
                                <project>
                                  <modelVersion>4.0.0</modelVersion>
                                  <groupId>org.acme</groupId>
                                  <artifactId>parent</artifactId>
                                  <version>1.0.0-SNAPSHOT</version>
                                  <packaging>pom</packaging>
                                  <modules>
                                    <module>app</module>
                                  </modules>
                                  <properties>
                                    <other.version>1.0</other.version>
                                  </properties>
                                  <dependencyManagement>
                                    <dependencies>
                                %s
                                    </dependencies>
                                  </dependencyManagement>
                                </project>
                                """.formatted(indent(AI_TELEMETRY_BOM_IMPORT)),
                        spec -> spec.path("pom.xml")),
                pom(
                        """
                                <project>
                                  <modelVersion>4.0.0</modelVersion>
                                  <parent>
                                    <groupId>org.acme</groupId>
                                    <artifactId>parent</artifactId>
                                    <version>1.0.0-SNAPSHOT</version>
                                  </parent>
                                  <artifactId>app</artifactId>
                                  <dependencies>
                                    <dependency>
                                      <groupId>io.quarkiverse.langfuse</groupId>
                                      <artifactId>quarkus-langfuse</artifactId>
                                      <version>${langfuse.version}</version>
                                    </dependency>
                                  </dependencies>
                                </project>
                                """,
                        """
                                <project>
                                  <modelVersion>4.0.0</modelVersion>
                                  <parent>
                                    <groupId>org.acme</groupId>
                                    <artifactId>parent</artifactId>
                                    <version>1.0.0-SNAPSHOT</version>
                                  </parent>
                                  <artifactId>app</artifactId>
                                  <dependencies>
                                    <dependency>
                                      <groupId>io.quarkiverse.aitelemetry</groupId>
                                      <artifactId>quarkus-ai-telemetry-langfuse</artifactId>
                                    </dependency>
                                  </dependencies>
                                </project>
                                """,
                        spec -> spec.path("app/pom.xml")));
    }

    @Test
    void projectWithoutQuarkusLangfuseIsUntouched() {
        rewriteRun(
                spec -> spec.expectedCyclesThatMakeChanges(0),
                pomXml("""
                        <project>
                          <modelVersion>4.0.0</modelVersion>
                          <groupId>org.acme</groupId>
                          <artifactId>app</artifactId>
                          <version>1.0.0-SNAPSHOT</version>
                          <dependencies>
                            <dependency>
                              <groupId>org.slf4j</groupId>
                              <artifactId>slf4j-api</artifactId>
                              <version>2.0.17</version>
                            </dependency>
                          </dependencies>
                        </project>
                        """));
    }

    @Test
    void alreadyMigratedProjectIsUntouchedSoASecondRunChangesNothing() {
        rewriteRun(
                spec -> spec.expectedCyclesThatMakeChanges(0),
                pomXml("""
                        <project>
                          <modelVersion>4.0.0</modelVersion>
                          <groupId>org.acme</groupId>
                          <artifactId>app</artifactId>
                          <version>1.0.0-SNAPSHOT</version>
                          <dependencyManagement>
                            <dependencies>
                        %s
                            </dependencies>
                          </dependencyManagement>
                          <dependencies>
                            <dependency>
                              <groupId>io.quarkiverse.aitelemetry</groupId>
                              <artifactId>quarkus-ai-telemetry-langfuse</artifactId>
                            </dependency>
                          </dependencies>
                        </project>
                        """.formatted(indent(AI_TELEMETRY_BOM_IMPORT))));
    }

    // A version-less dependency in a child POM is marked "No version provided" when the test parses it, because the child's
    // model is resolved before the run adds the BOM to the root POM. The marker is a test artifact: the plugin run on a
    // multi-module sample leaves no such text (spike/evidence/q3-multimodule-plugin-run.diff). So compare the printed
    // POM with the marker removed, and let the framework's own comparison see the actual text.
    private static final Pattern STALE_MODEL_MARKER = Pattern.compile("<!--~~\\(No version provided[^)]*\\)~~>-->");

    private static SourceSpecs pom(String before, String after) {
        return pom(before, after, spec -> {
        });
    }

    private static SourceSpecs pom(String before, String after, Consumer<SourceSpec<?>> customizer) {
        return pomXml(before, spec -> {
            spec.after(actual -> {
                assertThat(STALE_MODEL_MARKER.matcher(actual).replaceAll("")).isEqualTo(after.stripTrailing());
                return actual;
            });
            customizer.accept(spec);
        });
    }

    // Places a fragment at the depth of a dependency inside dependencyManagement, ready for a %s in the expected POM
    private static String indent(String fragment) {
        return fragment.lines()
                .map(line -> "      " + line)
                .collect(Collectors.joining("\n"));
    }
}
