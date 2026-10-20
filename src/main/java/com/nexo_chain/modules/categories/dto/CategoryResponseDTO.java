package com.nexo_chain.modules.categories.dto;

import com.nexo_chain.modules.categories.entity.CategoryEntity;

import java.time.LocalDateTime;
import java.util.UUID;

public record CategoryResponseDTO(
        UUID id,
        UUID companyId,
        String name,
        String description,
        Boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static CategoryResponseDTO fromEntity(CategoryEntity category) {

        return new CategoryResponseDTO(
                category.getId(),
                category.getCompany() != null ? category.getCompany().getId() : null,
                category.getName(),
                category.getDescription(),
                category.getActive(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
