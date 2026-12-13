package com.divakarhotels.exceptionhandler;

public class DuplicatePaymentException extends RuntimeException {

    public DuplicatePaymentException(String bookingReference) {
        super("A payment has already been processed for booking: " + bookingReference);
    }
}
