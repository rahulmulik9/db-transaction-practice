package com.rahul.no_rollback.exception;

// A checked exception, because it extends Exception and not RuntimeException.
public class PaymentFailedException extends Exception {

    public PaymentFailedException(String message) {
        super(message);
    }
}