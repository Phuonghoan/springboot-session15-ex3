package org.example.milktea.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProductRequest(

        @NotBlank(
                message = "Tên sản phẩm không được để trống"
        )
        String name,

        String description,

        @NotNull(
                message = "Giá không được để trống"
        )
        @DecimalMin(
                value = "0.0",
                inclusive = false,
                message = "Giá phải lớn hơn 0"
        )
        BigDecimal price,

        @NotBlank(
                message = "Size không được để trống"
        )
        String size,

        String toppings
) {
}
