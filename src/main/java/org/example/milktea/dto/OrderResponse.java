package org.example.milktea.dto;

import org.example.milktea.entity.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String customerEmail,
        LocalDateTime createdDate,
        OrderStatus status,
        BigDecimal totalMoney,
        List<OrderItemResponse> items
) {
}
