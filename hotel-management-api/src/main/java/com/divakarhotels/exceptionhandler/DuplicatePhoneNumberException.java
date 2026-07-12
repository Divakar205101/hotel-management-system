package com.divakarhotels.exceptionhandler;

/**
 * Raised when a user phone number already exists.
 */
public class DuplicatePhoneNumberException extends RuntimeException {

    public DuplicatePhoneNumberException(String phoneNumber) {
        super("User already exists with phone number: " + phoneNumber);
    }
}
