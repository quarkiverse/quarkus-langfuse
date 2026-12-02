package io.quarkiverse.aitelemetry.langfuse.api.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.lang.reflect.Method;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonProperty;

import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.introspect.BeanPropertyDefinition;
import tools.jackson.databind.json.JsonMapper;

/**
 * Asserts, across every generated model, that anything the serializer writes the builder can read back.
 *
 * <p>
 * Models are deserialized through their {@code Builder} with {@code @JsonPOJOBuilder(withPrefix = "")}, so Jackson
 * matches each wire key against the builder <em>method name</em>. Any property whose Java identifier differs from its
 * wire key is therefore dropped unless the builder method carries an explicit {@code @JsonProperty}.
 *
 * <p>
 * {@link BuilderDeserializationTests} pins the individual cases that exist in the spec today. This test instead checks
 * the invariant over all models, so it keeps its value as Langfuse adds, renames and removes properties.
 */
class BuilderPropertyParityTests {

    private static final String MODEL_PACKAGE_PATH = "io/quarkiverse/aitelemetry/langfuse/api/model";

    private final JsonMapper objectMapper = new JsonMapper();

    @Test
    @DisplayName("every serializable property is accepted by its model's builder")
    void everySerializablePropertyIsAcceptedByItsBuilder() {
        var mismatches = modelClasses()
                .map(this::describeMismatch)
                .filter(Objects::nonNull)
                .sorted()
                .toList();

        assertThat(mismatches)
                .as("properties the serializer writes but the builder cannot read back")
                .isEmpty();
    }

    @Test
    @DisplayName("the invariant is checked against a meaningful number of models")
    void coversTheGeneratedModels() {
        assertThat(modelClasses().filter(c -> builderOf(c) != null).count())
                .as("builder-deserialized model classes discovered")
                .isGreaterThan(100L);
    }

    private String describeMismatch(Class<?> model) {
        var builder = builderOf(model);
        String result = null;

        if (builder != null) {
            var accepted = acceptedNames(builder);
            var unreadable = serializedNames(model).stream()
                    .filter(name -> !accepted.contains(name))
                    .sorted()
                    .toList();

            if (!unreadable.isEmpty()) {
                result = "%s cannot read back %s".formatted(model.getSimpleName(), unreadable);
            }
        }

        return result;
    }

    private static Class<?> builderOf(Class<?> model) {
        var annotation = model.getAnnotation(JsonDeserialize.class);

        return ((annotation != null) && (annotation.builder() != Void.class)) ? annotation.builder() : null;
    }

    /**
     * The wire keys the serializer emits for a model. {@code @JsonAnyGetter} properties are excluded: their map
     * entries are inlined as arbitrary keys and read back through the matching {@code @JsonAnySetter}, so they never
     * travel under the property's own name.
     */
    private Set<String> serializedNames(Class<?> model) {
        var config = objectMapper.serializationConfig();
        var introspector = config.classIntrospectorInstance().forOperation(config);
        var type = objectMapper.constructType(model);

        return introspector
                .introspectForSerialization(type, introspector.introspectClassAnnotations(type))
                .findProperties()
                .stream()
                .filter(property -> !isAnyGetter(property))
                .map(BeanPropertyDefinition::getName)
                .collect(Collectors.toUnmodifiableSet());
    }

    private static boolean isAnyGetter(BeanPropertyDefinition property) {
        return property.hasGetter() && property.getGetter().hasAnnotation(JsonAnyGetter.class);
    }

    /** The wire keys a builder will accept: the {@code @JsonProperty} binding where present, the method name otherwise. */
    private static Set<String> acceptedNames(Class<?> builder) {
        return Arrays.stream(builder.getMethods())
                .filter(method -> method.getParameterCount() == 1)
                .map(method -> {
                    var annotation = method.getAnnotation(JsonProperty.class);
                    return ((annotation != null) && !annotation.value().isEmpty()) ? annotation.value() : method.getName();
                })
                .collect(Collectors.toUnmodifiableSet());
    }

    /**
     * Locates the generated models on disk. The client is a named module, so the package directory is not reachable
     * as a classloader resource; anchor on the code source of a supporting class that is generated regardless of the
     * spec's content instead.
     */
    private Stream<Class<?>> modelClasses() {
        var codeSource = AbstractOpenApiSchema.class.getProtectionDomain().getCodeSource();
        assertThat(codeSource).as("code source of the generated models").isNotNull();

        var packageDirectory = new File(directoryOf(codeSource.getLocation()), MODEL_PACKAGE_PATH);
        assertThat(packageDirectory).as("generated model package directory").isDirectory();

        return Stream.of(Objects.requireNonNull(packageDirectory.listFiles()))
                .map(File::getName)
                .filter(name -> name.endsWith(".class"))
                .filter(name -> !name.contains("$"))
                .map(name -> MODEL_PACKAGE_PATH.replace('/', '.') + "." + name.substring(0, name.length() - ".class".length()))
                .map(BuilderPropertyParityTests::load)
                .filter(Objects::nonNull);
    }

    private static File directoryOf(java.net.URL resource) {
        try {
            return new File(resource.toURI());
        } catch (URISyntaxException e) {
            throw new IllegalStateException("Could not resolve " + resource, e);
        }
    }

    private static Class<?> load(String className) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException | NoClassDefFoundError e) {
            return null;
        }
    }

    @Test
    @DisplayName("builder methods bind the original wire key when it differs from the Java identifier")
    void bindsDivergentNamesExplicitly() {
        var loadBearing = modelClasses()
                .filter(model -> builderOf(model) != null)
                .flatMap(model -> Arrays.stream(builderOf(model).getMethods())
                        .filter(method -> method.getParameterCount() == 1)
                        .filter(BuilderPropertyParityTests::rebindsWireKey)
                        .map(method -> "%s.%s -> %s()".formatted(
                                model.getSimpleName(),
                                method.getAnnotation(JsonProperty.class).value(),
                                method.getName())))
                .distinct()
                .sorted()
                .toList();

        assertThat(loadBearing)
                .as("builder methods whose @JsonProperty rebinds a wire key the method name would not match")
                .isNotEmpty();
    }

    /** Whether a builder method's {@code @JsonProperty} names something its own method name would not match. */
    private static boolean rebindsWireKey(Method method) {
        var annotation = method.getAnnotation(JsonProperty.class);

        return (annotation != null) && !annotation.value().isEmpty() && !annotation.value().equals(method.getName());
    }
}
