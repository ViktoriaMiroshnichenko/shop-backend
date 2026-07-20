package com.shop.order;

import java.math.BigDecimal;

/**
 * An order line: a specific product, its price at purchase time and the quantity.
 */
public record OrderItem(Long productId, String productName, BigDecimal unitPrice, int quantity) {

    public BigDecimal lineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
