package com.relayforge.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.relayforge.shared.web.ApiPaths;
import com.relayforge.shared.web.CorrelationIdFilter;

/**
 * CORS policy for the versioned API. Allowed origins come from {@code CORS_ALLOWED_ORIGINS}.
 * Credentials (cookies) are not allowed because the API uses bearer tokens.
 */
@Configuration(proxyBeanMethods = false)
public class CorsConfig {

    @Bean
    CorsConfigurationSource corsConfigurationSource(RelayForgeProperties properties) {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(properties.cors().allowedOrigins());
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of(
                HttpHeaders.AUTHORIZATION,
                HttpHeaders.CONTENT_TYPE,
                HttpHeaders.ACCEPT,
                CorrelationIdFilter.HEADER_NAME));
        cors.setExposedHeaders(List.of(CorrelationIdFilter.HEADER_NAME, HttpHeaders.LOCATION));
        cors.setAllowCredentials(false);
        cors.setMaxAge(properties.cors().maxAge());

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration(ApiPaths.V1 + "/**", cors);
        return source;
    }
}
