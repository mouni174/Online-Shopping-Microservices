package com.ecommerce.orderservice.exception;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(Long productId, Integer availableQuantity) {
        super("Insufficient stock for product " + productId
                + "; available quantity is " + availableQuantity);
    }
}
