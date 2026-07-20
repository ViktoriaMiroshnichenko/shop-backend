package com.shop.order;

import java.util.List;
import java.util.Optional;

/**
 * Order storage.
 */
public interface OrderRepository {

    List<Order> findAll();

    Optional<Order> findById(Long id);

    /** Saves a new order and assigns it an id. */
    Order save(List<OrderItem> items, java.time.Instant createdAt);
}
