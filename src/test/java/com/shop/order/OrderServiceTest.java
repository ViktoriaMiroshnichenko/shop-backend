package com.shop.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.shop.common.BusinessException;
import com.shop.order.dto.OrderItemRequest;
import com.shop.order.dto.OrderRequest;
import com.shop.product.InMemoryProductRepository;
import com.shop.product.Product;
import com.shop.product.ProductService;
import com.shop.product.dto.ProductRequest;

class OrderServiceTest {

    private ProductService productService;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(new InMemoryProductRepository());
        Clock fixedClock = Clock.fixed(Instant.parse("2026-07-17T10:00:00Z"), ZoneOffset.UTC);
        orderService = new OrderService(new InMemoryOrderRepository(), productService, fixedClock);
    }

    @Test
    void placingOrderReducesStockAndComputesTotal() {
        Product product = productService.create(
                new ProductRequest("Test product", new BigDecimal("100.00"), 5));

        OrderRequest request = new OrderRequest(List.of(new OrderItemRequest(product.getId(), 2)));
        Order order = orderService.place(request);

        assertThat(order.getTotal()).isEqualByComparingTo("200.00");
        assertThat(productService.getById(product.getId()).getStock()).isEqualTo(3);
    }

    @Test
    void placingOrderFailsWhenNotEnoughStock() {
        Product product = productService.create(
                new ProductRequest("Scarce item", new BigDecimal("100.00"), 1));

        OrderRequest request = new OrderRequest(List.of(new OrderItemRequest(product.getId(), 5)));

        assertThatThrownBy(() -> orderService.place(request))
                .isInstanceOf(BusinessException.class);
        // Stock must stay unchanged after a failed attempt.
        assertThat(productService.getById(product.getId()).getStock()).isEqualTo(1);
    }
}
