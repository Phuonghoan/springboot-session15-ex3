package org.example.milktea.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderItemRequest(

        @NotNull
        Long productId,

        @NotNull
        @Min(
                value = 1,
                message = "Số lượng phải lớn hơn 0"
        )
        Integer quantity
) {
}
