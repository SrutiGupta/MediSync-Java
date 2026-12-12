package com.medisync.exception;

import org.springframework.http.HttpStatus;

/**
 * Domain exception carrying an HTTP status code and user-facing message.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
