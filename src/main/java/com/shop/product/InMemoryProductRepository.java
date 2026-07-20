package com.shop.product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

/**
 * Simple thread-safe in-memory storage.
 * Data lives as long as the application is running.
 */
@Repository
public class InMemoryProductRepository implements ProductRepository {

    private final ConcurrentHashMap<Long, Product> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public InMemoryProductRepository() {
        // A bit of demo data so the catalog is not empty on startup.
        save(new Product(null, "Coffee beans", new BigDecimal("790.00"), 25));
        save(new Product(null, "Ceramic mug", new BigDecimal("450.00"), 40));
        save(new Product(null, "Teapot", new BigDecimal("1290.00"), 10));
    }

    @Override
    public List<Product> findAll() {
        return List.copyOf(storage.values());
    }

    @Override
    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Product save(Product product) {
        Long id = product.getId();
        if (id == null) {
            id = sequence.incrementAndGet();
            product = new Product(id, product.getName(), product.getPrice(), product.getStock());
        }
        storage.put(id, product);
        return product;
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
