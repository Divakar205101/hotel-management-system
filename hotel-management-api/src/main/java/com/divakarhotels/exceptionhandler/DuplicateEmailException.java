package com.divakarhotels.exceptionhandler;

/**
 * Raised when a user email address already exists.
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("User already exists with email: " + email);
    }
}
