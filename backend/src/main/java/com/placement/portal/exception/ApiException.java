package com.placement.portal.exception;

import org.springframework.http.HttpStatus;

/** Thrown by controllers and the auth interceptor; turned into {"message": ...} JSON. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() { return status; }
}
