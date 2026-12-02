package io.quarkiverse.aitelemetry.langfuse.deployment.config;

import static io.quarkus.runtime.annotations.ConfigPhase.BUILD_TIME;

import io.quarkiverse.aitelemetry.langfuse.deployment.devservices.config.LangfuseDevServicesConfig;
import io.quarkus.runtime.annotations.ConfigRoot;
import io.smallrye.config.ConfigMapping;

@ConfigRoot(phase = BUILD_TIME)
@ConfigMapping(prefix = "quarkus.ai-telemetry.langfuse")
public interface LangfuseBuildTimeConfig {
    /**
     * Dev services configuration.
     */
    LangfuseDevServicesConfig devservices();

    /**
     * OpenTelemetry integration configuration.
     */
    LangfuseOtelBuildTimeConfig otel();
}
