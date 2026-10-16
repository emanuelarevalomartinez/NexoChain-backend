package com.nexo_chain.modules.auth.dto;

import com.nexo_chain.modules.companies.dto.CompanyResponseDTO;
import com.nexo_chain.modules.users.entity.UserEntity;
import com.nexo_chain.modules.users.enums.UserRole;

import java.time.LocalDateTime;
import java.util.UUID;

public record LoginResponseDTO(
        UUID id,
        CompanyResponseDTO company,
        String fullName,
        String email,
        UserRole role,
        Boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        String accessToken,
        String refreshToken
) {

    public static LoginResponseDTO fromEntity(UserEntity user, String accessToken, String refreshToken) {

        return new LoginResponseDTO(
                user.getId(),
                user.getCompany() != null ? CompanyResponseDTO.fromEntity(user.getCompany()) : null,
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getActive(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                accessToken,
                refreshToken
        );
    }

}