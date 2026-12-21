package com.example.backend.service.impl;

public class PasswordResetDeliveryException extends RuntimeException {
    public PasswordResetDeliveryException(String message) {
        super(message);
    }

    public PasswordResetDeliveryException(String message, Throwable cause) {
        super(message, cause);
    }
}
