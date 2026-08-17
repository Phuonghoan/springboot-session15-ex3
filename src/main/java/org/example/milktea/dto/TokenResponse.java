package org.example.milktea.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        String tokenType
) {
}
