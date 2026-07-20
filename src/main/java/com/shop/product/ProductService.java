package com.shop.product;

import java.util.List;

import org.springframework.stereotype.Service;

import com.shop.common.BusinessException;
import com.shop.common.NotFoundException;
import com.shop.product.dto.ProductRequest;

/**
 * Business logic for the product catalog.
 */
@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> findAll() {
        return repository.findAll();
    }

    public Product getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product with id=" + id + " not found"));
    }

    public Product create(ProductRequest request) {
        Product product = new Product(null, request.name(), request.price(), request.stock());
        return repository.save(product);
    }

    public Product update(Long id, ProductRequest request) {
        Product product = getById(id);
        product.setName(request.name());
        product.setPrice(request.price());
        product.setStock(request.stock());
        return repository.save(product);
    }

    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new NotFoundException("Product with id=" + id + " not found");
        }
    }

    /**
     * Deducts stock when a product is purchased.
     * Called by the orders module.
     */
    public Product reduceStock(Long id, int quantity) {
        Product product = getById(id);
        if (product.getStock() < quantity) {
            throw new BusinessException("Not enough stock for \"" + product.getName()
                    + "\": " + product.getStock() + " available, " + quantity + " requested");
        }
        product.setStock(product.getStock() - quantity);
        return repository.save(product);
    }
}
