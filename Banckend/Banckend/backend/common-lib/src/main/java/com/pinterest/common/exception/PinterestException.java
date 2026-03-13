package com.pinterest.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Base exception for all Pinterest application exceptions.
 */
public class PinterestException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    public PinterestException(String message) {
        super(message);
        this.status = HttpStatus.INTERNAL_SERVER_ERROR;
        this.errorCode = "INTERNAL_ERROR";
    }

    public PinterestException(String message, HttpStatus status) {
        super(message);
        this.status = status;
        this.errorCode = "ERROR";
    }

    public PinterestException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
