package com.shop.order;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.shop.common.BusinessException;
import com.shop.common.NotFoundException;
import com.shop.order.dto.OrderItemRequest;
import com.shop.order.dto.OrderRequest;
import com.shop.product.Product;
import com.shop.product.ProductService;

/**
 * Placing and viewing orders.
 */
@Service
public class OrderService {

    private final OrderRepository repository;
    private final ProductService productService;
    private final Clock clock;

    public OrderService(OrderRepository repository, ProductService productService, Clock clock) {
        this.repository = repository;
        this.productService = productService;
        this.clock = clock;
    }

    public List<Order> findAll() {
        return repository.findAll();
    }

    public Order getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order with id=" + id + " not found"));
    }

    /**
     * Places an order: checks that every product is available, then deducts it from stock.
     * The check happens before any deduction so that a failure on one line item does not
     * leave the stock in a partially changed state.
     */
    public Order place(OrderRequest request) {
        // 1. Verify that every product exists and there is enough stock.
        for (OrderItemRequest item : request.items()) {
            Product product = productService.getById(item.productId());
            if (product.getStock() < item.quantity()) {
                throw new BusinessException("Not enough stock for \"" + product.getName()
                        + "\": " + product.getStock() + " available, " + item.quantity() + " requested");
            }
        }

        // 2. Deduct stock and build the order lines.
        List<OrderItem> lines = new ArrayList<>();
        for (OrderItemRequest item : request.items()) {
            Product product = productService.reduceStock(item.productId(), item.quantity());
            lines.add(new OrderItem(product.getId(), product.getName(), product.getPrice(), item.quantity()));
        }

        return repository.save(lines, clock.instant());
    }
}
