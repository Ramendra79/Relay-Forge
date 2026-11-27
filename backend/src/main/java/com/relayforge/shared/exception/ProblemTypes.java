package com.relayforge.shared.exception;

import java.net.URI;

/**
 * Stable RFC 9457 problem type identifiers. Clients may branch on these values; never change an
 * existing one. Framework-level errors (405, 415, ...) keep the default {@code about:blank} type.
 */
public final class ProblemTypes {

    private static final String PREFIX = "urn:relayforge:problem:";

    public static final URI VALIDATION_FAILED = URI.create(PREFIX + "validation-failed");
    public static final URI RESOURCE_NOT_FOUND = URI.create(PREFIX + "resource-not-found");
    public static final URI CONFLICT = URI.create(PREFIX + "conflict");
    public static final URI UNAUTHORIZED = URI.create(PREFIX + "unauthorized");
    public static final URI FORBIDDEN = URI.create(PREFIX + "forbidden");
    public static final URI INTERNAL_ERROR = URI.create(PREFIX + "internal-error");

    private ProblemTypes() {
    }
}
