package com.shop.product;

import java.util.List;
import java.util.Optional;

/**
 * Product storage. An abstraction over the storage mechanism —
 * the implementation can be swapped for a database without touching the service.
 */
public interface ProductRepository {

    List<Product> findAll();

    Optional<Product> findById(Long id);

    /** Saves a new product (id == null) or updates an existing one. */
    Product save(Product product);

    boolean deleteById(Long id);
}
