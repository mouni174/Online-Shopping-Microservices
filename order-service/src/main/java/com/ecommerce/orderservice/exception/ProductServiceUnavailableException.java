package com.ecommerce.orderservice.exception;

public class ProductServiceUnavailableException extends RuntimeException {

    public ProductServiceUnavailableException(Long productId) {
        super("Product Service returned an invalid response for product " + productId);
    }

    public ProductServiceUnavailableException(Long productId, Throwable cause) {
        super("Product Service is unavailable while retrieving product " + productId, cause);
    }
}
