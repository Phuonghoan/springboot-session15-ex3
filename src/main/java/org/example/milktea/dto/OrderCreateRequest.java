package org.example.milktea.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record OrderCreateRequest(

        @NotEmpty(
                message = "Đơn hàng phải có ít nhất một sản phẩm"
        )
        List<@Valid OrderItemRequest> items
) {
}