package com.relayforge.shared.exception;

import org.springframework.http.HttpStatus;

/** A requested resource does not exist, or is not visible to the caller's organization. */
public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String resourceType, Object identifier) {
        super(HttpStatus.NOT_FOUND, ProblemTypes.RESOURCE_NOT_FOUND, "Resource not found",
                "%s '%s' was not found.".formatted(resourceType, identifier));
    }
}
