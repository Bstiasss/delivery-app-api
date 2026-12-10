package com.deliveryapp.backend.complaint.exception;

public class ComplaintNotFoundException extends RuntimeException {
    public ComplaintNotFoundException(Long id) {
        super("No se encontró el reclamo con ID: " + id);
    }
}