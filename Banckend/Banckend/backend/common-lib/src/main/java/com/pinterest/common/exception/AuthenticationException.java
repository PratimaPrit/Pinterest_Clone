package com.pinterest.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown for authentication failures.
 */
public class AuthenticationException extends PinterestException {

    public AuthenticationException(String message) {
        super(message, HttpStatus.UNAUTHORIZED, "AUTHENTICATION_FAILED");
    }

    public static AuthenticationException invalidCredentials() {
        return new AuthenticationException("Invalid username or password");
    }

    public static AuthenticationException tokenExpired() {
        return new AuthenticationException("Token has expired");
    }

    public static AuthenticationException invalidToken() {
        return new AuthenticationException("Invalid token");
    }

    public static AuthenticationException accountLocked(long remainingSeconds) {
        return new AuthenticationException("Account is locked. Please try again in " + remainingSeconds + " seconds");
    }
}
