package com.nexo_chain.modules.products.dto;

import com.nexo_chain.modules.products.entity.ProductEntity;
import com.nexo_chain.modules.products.enums.UnitOfMeasure;

import java.time.LocalDateTime;
import java.util.UUID;

public record ProductResponseDTO(
        UUID id,
        UUID companyId,
        String sku,
        String name,
        String description,
        String category,
        UnitOfMeasure unitOfMeasure,
        Boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static ProductResponseDTO fromEntity(ProductEntity product) {

        return new ProductResponseDTO(
                product.getId(),
                product.getCompany() != null ? product.getCompany().getId() : null,
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getCategory(),
                product.getUnitOfMeasure(),
                product.getActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
