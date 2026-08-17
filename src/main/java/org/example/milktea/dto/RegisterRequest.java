package org.example.milktea.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "Số điện thoại không được để trống")
        String phone,

        @NotBlank(message = "Email không được để trống")
        @Email(message = "Email không đúng định dạng")
        String email,

        @NotBlank(message = "Password không được để trống")
        @Size(
                min = 6,
                message = "Password phải có ít nhất 6 ký tự"
        )
        String password
) {
}