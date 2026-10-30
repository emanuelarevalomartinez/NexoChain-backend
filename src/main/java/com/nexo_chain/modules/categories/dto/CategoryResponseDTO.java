package com.nexo_chain.modules.categories.dto;

import com.nexo_chain.modules.categories.entity.CategoryEntity;
import com.nexo_chain.shared.files.ImageUrlResolver;
import com.nexo_chain.shared.files.ImageFolder;

import java.time.LocalDateTime;
import java.util.UUID;

public record CategoryResponseDTO(
        UUID id,
        UUID companyId,
        String name,
        String description,
        String imageUrl,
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
                ImageUrlResolver.resolve(ImageFolder.CATEGORIES, category.getId(), category.getImageFileName()),
                category.getActive(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
