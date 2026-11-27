package com.relayforge.shared.security;

import java.util.List;

import com.relayforge.shared.web.ApiPaths;

/**
 * The only paths reachable without authentication. Everything else is denied by default.
 * Adding a path here is a security decision: keep the list short and review every change.
 */
public final class PublicEndpoints {

    /**
     * Always public. Actuator paths are listed explicitly; in production they are served on a
     * separate management port that is not published outside the private network.
     */
    public static final List<String> ALWAYS = List.of(
            "/error",
            ApiPaths.V1 + "/system/status",
            "/actuator/health",
            "/actuator/health/liveness",
            "/actuator/health/readiness",
            "/actuator/info",
            "/actuator/prometheus");

    /** Public only where springdoc is enabled (the dev profile). */
    public static final List<String> API_DOCS = List.of(
            "/v3/api-docs",
            "/v3/api-docs/**",
            "/swagger-ui.html",
            "/swagger-ui/**");

    private PublicEndpoints() {
    }
}
