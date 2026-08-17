package org.example.milktea.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal priceBuy,
        BigDecimal subtotal
) {
}
