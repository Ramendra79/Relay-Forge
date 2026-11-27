package com.relayforge.shared.exception;

import org.springframework.http.HttpStatus;

/** The request conflicts with the current state of a resource (duplicate key, stale version, ...). */
public class ConflictException extends ApiException {

    public ConflictException(String detail) {
        super(HttpStatus.CONFLICT, ProblemTypes.CONFLICT, "Conflict", detail);
    }
}
