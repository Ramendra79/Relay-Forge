package com.relayforge.shared.web;

/**
 * Canonical API path prefixes. Controllers compose their mappings from these constants,
 * e.g. {@code @RequestMapping(ApiPaths.V1 + "/workflows")}.
 */
public final class ApiPaths {

    public static final String V1 = "/api/v1";

    private ApiPaths() {
    }
}
