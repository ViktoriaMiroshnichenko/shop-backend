package com.shop.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * A placed order: a set of line items and their total cost.
 */
public class Order {

    private final Long id;
    private final List<OrderItem> items;
    private final Instant createdAt;

    public Order(Long id, List<OrderItem> items, Instant createdAt) {
        this.id = id;
        this.items = List.copyOf(items);
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public BigDecimal getTotal() {
        return items.stream()
                .map(OrderItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
