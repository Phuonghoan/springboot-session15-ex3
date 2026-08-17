package org.example.milktea.dto;

import jakarta.validation.constraints.NotNull;
import org.example.milktea.entity.OrderStatus;

public record OrderStatusUpdateRequest(

        @NotNull
        OrderStatus status
) {
}
