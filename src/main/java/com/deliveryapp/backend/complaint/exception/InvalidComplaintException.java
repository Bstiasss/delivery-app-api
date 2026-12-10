package com.deliveryapp.backend.complaint.exception;

public class InvalidComplaintException extends RuntimeException {
    public InvalidComplaintException(String message) {
        super(message);
    }
}