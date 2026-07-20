package com.shop.order.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.shop.order.Order;

/**
 * Order representation used in API responses.
 */
public record OrderResponse(Long id, Instant createdAt, List<Item> items, BigDecimal total) {

    public record Item(Long productId, String productName, BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {
    }

    public static OrderResponse from(Order order) {
        List<Item> items = order.getItems().stream()
                .map(item -> new Item(
                        item.productId(),
                        item.productName(),
                        item.unitPrice(),
                        item.quantity(),
                        item.lineTotal()))
                .toList();
        return new OrderResponse(order.getId(), order.getCreatedAt(), items, order.getTotal());
    }
}
