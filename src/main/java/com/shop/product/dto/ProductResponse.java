package com.shop.product.dto;

import java.math.BigDecimal;

import com.shop.product.Product;

/**
 * Product representation used in API responses.
 */
public record ProductResponse(Long id, String name, BigDecimal price, int stock) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getPrice(), product.getStock());
    }
}
