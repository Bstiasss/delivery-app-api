package com.deliveryapp.backend.user.exception;

public class DeliveryAddressNotFoundException extends RuntimeException {
    public DeliveryAddressNotFoundException(Long id) {
        super("Delivery Address not found with id " + id);
    }
}
