package com.shop.common;

/**
 * Thrown when a business rule is violated (e.g. a product is out of stock).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
