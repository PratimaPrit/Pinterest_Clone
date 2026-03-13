package com.pinterest.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when a duplicate resource is found.
 */
public class DuplicateResourceException extends PinterestException {

    public DuplicateResourceException(String message) {
        super(message, HttpStatus.CONFLICT, "DUPLICATE_RESOURCE");
    }

    public static DuplicateResourceException email(String email) {
        return new DuplicateResourceException("Email already exists: " + email);
    }

    public static DuplicateResourceException username(String username) {
        return new DuplicateResourceException("Username already exists: " + username);
    }
}
