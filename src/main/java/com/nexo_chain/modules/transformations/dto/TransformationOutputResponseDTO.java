package com.nexo_chain.modules.transformations.dto;

import com.nexo_chain.modules.transformation_outputs.entity.TransformationOutputEntity;

import java.math.BigDecimal;
import java.util.UUID;

public record TransformationOutputResponseDTO(
        UUID id,
        UUID transformationId,
        UUID lotId,
        String lotCode,
        UUID productId,
        String productName,
        BigDecimal quantityProduced
) {

    public static TransformationOutputResponseDTO fromEntity(TransformationOutputEntity output) {

        return new TransformationOutputResponseDTO(
                output.getId(),
                output.getTransformation() != null ? output.getTransformation().getId() : null,
                output.getLot() != null ? output.getLot().getId() : null,
                output.getLot() != null ? output.getLot().getLotCode() : null,
                output.getLot() != null && output.getLot().getProduct() != null
                        ? output.getLot().getProduct().getId() : null,
                output.getLot() != null && output.getLot().getProduct() != null
                        ? output.getLot().getProduct().getName() : null,
                output.getQuantityProduced()
        );
    }
}
