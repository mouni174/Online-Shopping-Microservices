package com.ecommerce.orderservice.exception;

public class ProductUnavailableException extends RuntimeException {

    public ProductUnavailableException(Long productId) {
        super("Product with ID " + productId + " is unavailable");
    }
}
