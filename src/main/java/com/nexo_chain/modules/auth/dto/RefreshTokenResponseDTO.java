package com.nexo_chain.modules.auth.dto;

public record RefreshTokenResponseDTO(
        String accessToken,
        String refreshToken
) {
}
