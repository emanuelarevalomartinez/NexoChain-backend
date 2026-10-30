package com.nexo_chain.modules.users.dto;

import com.nexo_chain.modules.users.entity.UserEntity;
import com.nexo_chain.shared.files.ImageUrlResolver;
import com.nexo_chain.shared.files.ImageFolder;
import com.nexo_chain.modules.users.enums.UserRole;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponseDTO(
        UUID id,
        UUID companyId,
        String fullName,
        String email,
        String imageUrl,
        UserRole role,
        Boolean isActive,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static UserResponseDTO fromEntity(UserEntity user) {

        return new UserResponseDTO(
                user.getId(),
                user.getCompany() != null ? user.getCompany().getId() : null,
                user.getFullName(),
                user.getEmail(),
                ImageUrlResolver.resolve(ImageFolder.USERS, user.getId(), user.getImageFileName()),
                user.getRole(),
                user.getActive(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

}
