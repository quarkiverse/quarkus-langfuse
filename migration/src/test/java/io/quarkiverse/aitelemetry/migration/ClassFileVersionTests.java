package io.quarkiverse.aitelemetry.migration;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * Guards the Java 17 bytecode level of the migration jar. {@code quarkus update} runs OpenRewrite in the user's JVM, and a
 * Quarkus 3
 * project migrating from 0.9.x may well run JDK 17. A class file newer than that fails there with
 * {@code UnsupportedClassVersionError}, the old version property stays in place, and {@code quarkus update} still reports
 * {@code BUILD SUCCESS}. The other recipe dependencies of {@code quarkus-update-recipes} are Java 17 bytecode too.
 */
class ClassFileVersionTests {
    // Class file major version of Java 17
    private static final int JAVA_17_MAJOR_VERSION = 61;

    @Test
    void mainClassesAreJava17Bytecode() throws Exception {
        var classesDirectory = Paths
                .get(RemoveGradleDependencyVersions.class.getProtectionDomain().getCodeSource().getLocation().toURI());

        try (Stream<Path> files = Files.walk(classesDirectory)) {
            var classFiles = files.filter(file -> file.toString().endsWith(".class")).toList();

            assertThat(classFiles).isNotEmpty();
            assertThat(classFiles)
                    .allSatisfy(
                            file -> assertThat(majorVersion(file)).as("major version of %s", classesDirectory.relativize(file))
                                    .isLessThanOrEqualTo(JAVA_17_MAJOR_VERSION));
        }
    }

    // Class file header: magic (4 bytes), minor version (2 bytes), major version (2 bytes)
    private static int majorVersion(Path classFile) {
        try (var in = new DataInputStream(Files.newInputStream(classFile))) {
            in.skipNBytes(6);
            return in.readUnsignedShort();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
