package com.nexo_chain.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefreshTokenDTO(

        @NotBlank(message = "Refresh token is required")
        @Size(max = 512, message = "Refresh token cannot exceed 512 characters")
        String refreshToken
) {
}