package io.quarkiverse.aitelemetry.langfuse.runtime.otel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.quarkiverse.aitelemetry.langfuse.config.LangfuseOtelConfig;
import io.quarkiverse.aitelemetry.langfuse.config.LangfuseOtelConfig.ProxyOptionsConfig;
import io.quarkus.tls.TlsConfiguration;
import io.quarkus.tls.TlsConfigurationRegistry;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.http.HttpClientOptions;
import io.vertx.core.net.ClientSSLOptions;
import io.vertx.core.net.PemTrustOptions;
import io.vertx.core.net.ProxyOptions;
import io.vertx.core.net.ProxyType;

/**
 * {@code TlsConfigUtils} sources trust options, key/cert options and trustAll from
 * {@link TlsConfiguration#getClientSSLOptions()}, so stubbing that is what makes a {@link TlsConfiguration} behave like
 * a real one here. End-to-end trust-store propagation over a real TLS handshake is additionally covered by the
 * deployment module's {@code BaseHttpsSpanExportTests}.
 */
class LangfuseHttpClientOptionsCustomizerTests {
    private static final URI HTTPS_URI = URI.create("https://langfuse.example.com");
    private static final URI HTTP_URI = URI.create("http://langfuse.example.com");
    private static final String TLS_CONFIGURATION_NAME = "langfuse";
    private static final List<String> JDK_PROXY_PROPERTIES = List.of(
            "http.proxyHost", "http.proxyPort", "http.proxyUser", "http.proxyPassword",
            "https.proxyHost", "https.proxyPort", "https.proxyUser", "https.proxyPassword");

    private LangfuseOtelConfig config;
    private TlsConfigurationRegistry registry;
    private ProxyOptionsConfig proxyConfig;
    private Map<String, Optional<String>> originalJdkProxyProperties;

    @BeforeEach
    void setUp() {
        this.originalJdkProxyProperties = JDK_PROXY_PROPERTIES.stream()
                .collect(Collectors.toUnmodifiableMap(Function.identity(),
                        name -> Optional.ofNullable(System.getProperty(name))));
        JDK_PROXY_PROPERTIES.forEach(System::clearProperty);

        this.proxyConfig = mock(ProxyOptionsConfig.class);
        when(this.proxyConfig.enabled()).thenReturn(false);
        when(this.proxyConfig.host()).thenReturn(Optional.empty());
        when(this.proxyConfig.port()).thenReturn(OptionalInt.empty());
        when(this.proxyConfig.username()).thenReturn(Optional.empty());
        when(this.proxyConfig.password()).thenReturn(Optional.empty());

        this.config = mock(LangfuseOtelConfig.class);
        when(this.config.tlsConfigurationName()).thenReturn(Optional.empty());
        when(this.config.proxyOptions()).thenReturn(this.proxyConfig);

        // the configurations are built up front: stubbing a mock inside an unfinished when(...) confuses Mockito
        var namedConfiguration = Optional.of(mockTlsConfiguration(false));
        var defaultConfiguration = Optional.of(mockTlsConfiguration(false));

        this.registry = mock(TlsConfigurationRegistry.class);
        when(this.registry.get(anyString())).thenReturn(Optional.empty());
        when(this.registry.get(TLS_CONFIGURATION_NAME)).thenReturn(namedConfiguration);
        when(this.registry.getDefault()).thenReturn(defaultConfiguration);
    }

    @AfterEach
    void restoreJdkProxyProperties() {
        for (var property : this.originalJdkProxyProperties.entrySet()) {
            property.getValue()
                    .ifPresentOrElse(value -> System.setProperty(property.getKey(), value),
                            () -> System.clearProperty(property.getKey()));
        }
    }

    @Test
    void httpsUsesNamedTlsConfiguration() {
        when(this.config.tlsConfigurationName()).thenReturn(Optional.of(TLS_CONFIGURATION_NAME));

        var options = customize(HTTPS_URI);

        // isForceSni mirrors TlsConfiguration#usesSni, one of the few settings TlsConfigUtils reads straight off the
        // configuration on both Quarkus lines, so it shows the resolved configuration really was applied
        assertThat(options)
                .returns(true, HttpClientOptions::isSsl)
                .returns(true, HttpClientOptions::isUseAlpn)
                .returns(true, HttpClientOptions::isForceSni)
                .returns(false, HttpClientOptions::isTrustAll)
                .returns(true, HttpClientOptions::isVerifyHost);

        verify(this.registry).get(TLS_CONFIGURATION_NAME);
        verify(this.registry, never()).getDefault();
    }

    @Test
    void httpsWithoutNameUsesDefaultTlsConfiguration() {
        var options = customize(HTTPS_URI);

        assertThat(options)
                .returns(true, HttpClientOptions::isSsl)
                .returns(true, HttpClientOptions::isUseAlpn)
                .returns(true, HttpClientOptions::isForceSni);

        verify(this.registry, never()).get(anyString());
        verify(this.registry).getDefault();
    }

    @Test
    void httpsWithoutAnyTlsConfigurationStillEnablesSslAndAlpn() {
        when(this.registry.getDefault()).thenReturn(Optional.empty());

        var options = customize(HTTPS_URI);

        assertThat(options)
                .returns(true, HttpClientOptions::isSsl)
                .returns(true, HttpClientOptions::isUseAlpn)
                .returns(false, HttpClientOptions::isForceSni)
                .returns(null, HttpClientOptions::getTrustOptions);
    }

    @Test
    void httpsForcesAlpnEvenWhenTheIncomingOptionsDisableIt() {
        when(this.config.tlsConfigurationName()).thenReturn(Optional.of(TLS_CONFIGURATION_NAME));

        var options = customize(HTTPS_URI, new HttpClientOptions().setUseAlpn(false));

        assertThat(options)
                .returns(true, HttpClientOptions::isSsl)
                .returns(true, HttpClientOptions::isUseAlpn);
    }

    /**
     * The case the dual-Quarkus-line constraint used to rule out: {@code TlsConfigUtils} copies the TLS
     * configuration's own ALPN flag onto the options, so a configuration that disables ALPN would silently win
     * were it not for the {@code setUseAlpn(true)} that follows it in the customizer.
     */
    @Test
    void httpsForcesAlpnEvenWhenTheTlsConfigurationDisablesIt() {
        // built before the when(...) below: stubbing a mock inside an unfinished when(...) confuses Mockito
        var configuration = Optional.of(mockTlsConfiguration(false, new ClientSSLOptions().setUseAlpn(false)));

        when(this.registry.get(TLS_CONFIGURATION_NAME)).thenReturn(configuration);
        when(this.config.tlsConfigurationName()).thenReturn(Optional.of(TLS_CONFIGURATION_NAME));

        var options = customize(HTTPS_URI);

        assertThat(options)
                .returns(true, HttpClientOptions::isSsl)
                .returns(true, HttpClientOptions::isUseAlpn);
    }

    /** Proves the resolved configuration's trust material actually reaches the HTTP client, not just its flags. */
    @Test
    void httpsAppliesTrustOptionsFromTheTlsConfiguration() {
        var trustOptions = new PemTrustOptions().addCertValue(Buffer.buffer("not-a-real-certificate"));
        // built before the when(...) below: stubbing a mock inside an unfinished when(...) confuses Mockito
        var configuration = Optional.of(mockTlsConfiguration(false, new ClientSSLOptions().setTrustOptions(trustOptions)));

        when(this.registry.get(TLS_CONFIGURATION_NAME)).thenReturn(configuration);
        when(this.config.tlsConfigurationName()).thenReturn(Optional.of(TLS_CONFIGURATION_NAME));

        var options = customize(HTTPS_URI);

        assertThat(options.getTrustOptions())
                .isEqualTo(trustOptions);
    }

    @Test
    void httpsSchemeIsCaseInsensitive() {
        var options = customize(URI.create("HTTPS://langfuse.example.com"));

        assertThat(options)
                .returns(true, HttpClientOptions::isSsl)
                .returns(true, HttpClientOptions::isUseAlpn);
    }

    @Test
    void httpLeavesOptionsUntouched() {
        when(this.config.tlsConfigurationName()).thenReturn(Optional.of(TLS_CONFIGURATION_NAME));

        var options = customize(HTTP_URI);

        assertThat(options.toJson())
                .isEqualTo(new HttpClientOptions().toJson());
    }

    @Test
    void httpDoesNotTouchTlsRegistry() {
        when(this.config.tlsConfigurationName()).thenReturn(Optional.of(TLS_CONFIGURATION_NAME));

        customize(HTTP_URI);

        verifyNoInteractions(this.registry);
    }

    @Test
    void httpIgnoresUnknownTlsConfigurationName() {
        when(this.config.tlsConfigurationName()).thenReturn(Optional.of("does-not-exist"));

        var options = customize(HTTP_URI);

        assertThat(options.toJson())
                .isEqualTo(new HttpClientOptions().toJson());
    }

    @Test
    void unknownTlsConfigurationNameFailsFast() {
        when(this.config.tlsConfigurationName()).thenReturn(Optional.of("does-not-exist"));

        assertThatThrownBy(() -> new LangfuseHttpClientOptionsCustomizer(HTTPS_URI, this.config, this.registry))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("does-not-exist");
    }

    @Test
    void trustAllDisablesCertificateAndHostVerification() {
        var trustAllConfiguration = Optional.of(mockTlsConfiguration(true));
        when(this.registry.get("trust-all")).thenReturn(trustAllConfiguration);
        when(this.config.tlsConfigurationName()).thenReturn(Optional.of("trust-all"));

        var options = customize(HTTPS_URI);

        assertThat(options)
                .returns(true, HttpClientOptions::isSsl)
                .returns(true, HttpClientOptions::isTrustAll)
                .returns(false, HttpClientOptions::isVerifyHost);
    }

    @Test
    void defaultTrustAllDisablesCertificateAndHostVerification() {
        var trustAllConfiguration = Optional.of(mockTlsConfiguration(true));
        when(this.registry.getDefault()).thenReturn(trustAllConfiguration);

        var options = customize(HTTPS_URI);

        assertThat(options)
                .returns(true, HttpClientOptions::isTrustAll)
                .returns(false, HttpClientOptions::isVerifyHost);
    }

    @Test
    void proxyDisabledIgnoresConfiguredHostAndJdkSystemProperties() {
        when(this.proxyConfig.host()).thenReturn(Optional.of("proxy.example.com"));
        System.setProperty("https.proxyHost", "jdk-proxy.example.com");
        System.setProperty("http.proxyHost", "jdk-proxy.example.com");

        assertThat(List.of(customize(HTTPS_URI), customize(HTTP_URI)))
                .extracting(HttpClientOptions::getProxyOptions)
                .containsOnlyNulls();
    }

    @Test
    void httpsUsesConfiguredProxy() {
        enableProxy("proxy.example.com", 8888, "proxy-user", "proxy-secret");
        System.setProperty("https.proxyHost", "jdk-proxy.example.com");

        var options = customize(HTTPS_URI);

        assertThat(options)
                .returns(true, HttpClientOptions::isSsl)
                .extracting(HttpClientOptions::getProxyOptions)
                .isNotNull()
                .returns(ProxyType.HTTP, ProxyOptions::getType)
                .returns("proxy.example.com", ProxyOptions::getHost)
                .returns(8888, ProxyOptions::getPort)
                .returns("proxy-user", ProxyOptions::getUsername)
                .returns("proxy-secret", ProxyOptions::getPassword);
    }

    @Test
    void httpUsesConfiguredProxyWithoutTls() {
        enableProxy("proxy.example.com", 8888, "proxy-user", "proxy-secret");

        var options = customize(HTTP_URI);

        assertThat(options)
                .returns(false, HttpClientOptions::isSsl)
                .returns(null, HttpClientOptions::getTrustOptions)
                .extracting(HttpClientOptions::getProxyOptions)
                .isNotNull()
                .returns("proxy.example.com", ProxyOptions::getHost)
                .returns(8888, ProxyOptions::getPort);

        verifyNoInteractions(this.registry);
    }

    @Test
    void configuredProxyWithoutPortAndCredentialsUsesVertxDefaults() {
        when(this.proxyConfig.enabled()).thenReturn(true);
        when(this.proxyConfig.host()).thenReturn(Optional.of("proxy.example.com"));

        var options = customize(HTTPS_URI);

        assertThat(options.getProxyOptions())
                .isNotNull()
                .returns("proxy.example.com", ProxyOptions::getHost)
                .returns(ProxyOptions.DEFAULT_PORT, ProxyOptions::getPort)
                .returns(null, ProxyOptions::getUsername)
                .returns(null, ProxyOptions::getPassword);
    }

    @Test
    void httpsProxyFallsBackToJdkHttpsSystemProperties() {
        when(this.proxyConfig.enabled()).thenReturn(true);
        System.setProperty("https.proxyHost", "https-proxy.example.com");
        System.setProperty("https.proxyPort", "8443");
        System.setProperty("https.proxyUser", "https-user");
        System.setProperty("https.proxyPassword", "https-secret");
        System.setProperty("http.proxyHost", "http-proxy.example.com");
        System.setProperty("http.proxyPort", "8080");

        var options = customize(HTTPS_URI);

        assertThat(options.getProxyOptions())
                .isNotNull()
                .returns(ProxyType.HTTP, ProxyOptions::getType)
                .returns("https-proxy.example.com", ProxyOptions::getHost)
                .returns(8443, ProxyOptions::getPort)
                .returns("https-user", ProxyOptions::getUsername)
                .returns("https-secret", ProxyOptions::getPassword);
    }

    @Test
    void httpProxyFallsBackToJdkHttpSystemProperties() {
        when(this.proxyConfig.enabled()).thenReturn(true);
        System.setProperty("http.proxyHost", "http-proxy.example.com");
        System.setProperty("http.proxyPort", "8080");
        System.setProperty("http.proxyUser", "http-user");
        System.setProperty("http.proxyPassword", "http-secret");
        System.setProperty("https.proxyHost", "https-proxy.example.com");

        var options = customize(HTTP_URI);

        assertThat(options)
                .returns(false, HttpClientOptions::isSsl)
                .extracting(HttpClientOptions::getProxyOptions)
                .isNotNull()
                .returns("http-proxy.example.com", ProxyOptions::getHost)
                .returns(8080, ProxyOptions::getPort)
                .returns("http-user", ProxyOptions::getUsername)
                .returns("http-secret", ProxyOptions::getPassword);
    }

    @Test
    void jdkSystemPropertiesWithoutPortUseSchemeDefaultPort() {
        when(this.proxyConfig.enabled()).thenReturn(true);
        System.setProperty("https.proxyHost", "https-proxy.example.com");
        System.setProperty("http.proxyHost", "http-proxy.example.com");

        assertThat(List.of(customize(HTTPS_URI), customize(HTTP_URI)))
                .extracting(HttpClientOptions::getProxyOptions)
                .extracting(ProxyOptions::getHost, ProxyOptions::getPort)
                .containsExactly(
                        tuple("https-proxy.example.com", 443),
                        tuple("http-proxy.example.com", 80));
    }

    @Test
    void jdkSystemPropertiesIgnoreBlankCredentials() {
        when(this.proxyConfig.enabled()).thenReturn(true);
        System.setProperty("https.proxyHost", "https-proxy.example.com");
        System.setProperty("https.proxyUser", " ");
        System.setProperty("https.proxyPassword", "");

        var options = customize(HTTPS_URI);

        assertThat(options.getProxyOptions())
                .isNotNull()
                .returns(null, ProxyOptions::getUsername)
                .returns(null, ProxyOptions::getPassword);
    }

    @Test
    void jdkProxyHostNoneMeansNoProxy() {
        when(this.proxyConfig.enabled()).thenReturn(true);
        System.setProperty("https.proxyHost", "none");

        var options = customize(HTTPS_URI);

        assertThat(options.getProxyOptions())
                .isNull();
    }

    @Test
    void proxyEnabledWithoutHostOrJdkSystemPropertiesMeansNoProxy() {
        when(this.proxyConfig.enabled()).thenReturn(true);

        assertThat(List.of(customize(HTTPS_URI), customize(HTTP_URI)))
                .extracting(HttpClientOptions::getProxyOptions)
                .containsOnlyNulls();
    }

    private void enableProxy(String host, int port, String username, String password) {
        when(this.proxyConfig.enabled()).thenReturn(true);
        when(this.proxyConfig.host()).thenReturn(Optional.of(host));
        when(this.proxyConfig.port()).thenReturn(OptionalInt.of(port));
        when(this.proxyConfig.username()).thenReturn(Optional.of(username));
        when(this.proxyConfig.password()).thenReturn(Optional.of(password));
    }

    private HttpClientOptions customize(URI baseUri) {
        return customize(baseUri, new HttpClientOptions());
    }

    private HttpClientOptions customize(URI baseUri, HttpClientOptions options) {
        new LangfuseHttpClientOptionsCustomizer(baseUri, this.config, this.registry).accept(options);

        return options;
    }

    private static TlsConfiguration mockTlsConfiguration(boolean isTrustAll) {
        return mockTlsConfiguration(isTrustAll, null);
    }

    /**
     * {@code getSslEngineOptions} is stubbed because TlsConfigUtils calls {@code ifPresent} on it and would NPE on
     * Mockito's null default. A null {@code clientSslOptions} is the "configuration carries no SSL options" case,
     * which TlsConfigUtils tolerates.
     */
    private static TlsConfiguration mockTlsConfiguration(boolean isTrustAll, ClientSSLOptions clientSslOptions) {
        var configuration = mock(TlsConfiguration.class);
        when(configuration.isTrustAll()).thenReturn(isTrustAll);
        when(configuration.usesSni()).thenReturn(true);
        when(configuration.getHostnameVerificationAlgorithm()).thenReturn(Optional.empty());
        when(configuration.getSslEngineOptions()).thenReturn(Optional.empty());
        when(configuration.getClientSSLOptions()).thenReturn(clientSslOptions);

        return configuration;
    }
}
