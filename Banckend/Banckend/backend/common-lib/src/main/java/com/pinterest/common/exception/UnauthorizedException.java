package com.pinterest.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown for authorization failures.
 */
public class UnauthorizedException extends PinterestException {

    public UnauthorizedException(String message) {
        super(message, HttpStatus.FORBIDDEN, "UNAUTHORIZED");
    }

    public static UnauthorizedException accessDenied() {
        return new UnauthorizedException("Access denied");
    }

    public static UnauthorizedException insufficientPermissions() {
        return new UnauthorizedException("Insufficient permissions to perform this action");
    }
}
