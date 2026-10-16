package com.nexo_chain.modules.products.product_components.dto;


import com.nexo_chain.modules.products.product_components.entity.ProductComponentEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProductComponentResponseDTO(
        UUID id,
        UUID productId,
        String productName,
        UUID componentProductId,
        String componentProductName,
        BigDecimal quantity,
        LocalDateTime createdAt
) {

    public static ProductComponentResponseDTO fromEntity(ProductComponentEntity entity) {

        return new ProductComponentResponseDTO(
                entity.getId(),
                entity.getProduct() != null ? entity.getProduct().getId() : null,
                entity.getProduct() != null ? entity.getProduct().getName() : null,
                entity.getComponentProduct() != null ? entity.getComponentProduct().getId() : null,
                entity.getComponentProduct() != null ? entity.getComponentProduct().getName() : null,
                entity.getQuantity(),
                entity.getCreatedAt()
        );
    }
}
