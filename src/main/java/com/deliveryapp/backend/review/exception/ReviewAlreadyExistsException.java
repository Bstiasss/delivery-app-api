package com.deliveryapp.backend.review.exception;

public class ReviewAlreadyExistsException extends RuntimeException {
    public ReviewAlreadyExistsException(Long orderId) {
        super("El pedido con id " + orderId + " ya tiene una reseña registrada");
    }
}