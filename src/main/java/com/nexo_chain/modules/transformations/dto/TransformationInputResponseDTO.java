package com.nexo_chain.modules.transformations.dto;

import com.nexo_chain.modules.transformation_inputs.entity.TransformationInputEntity;

import java.math.BigDecimal;
import java.util.UUID;

public record TransformationInputResponseDTO(
        UUID id,
        UUID transformationId,
        UUID lotId,
        String lotCode,
        UUID productId,
        String productName,
        BigDecimal quantityConsumed
) {

    public static TransformationInputResponseDTO fromEntity(TransformationInputEntity input) {

        return new TransformationInputResponseDTO(
                input.getId(),
                input.getTransformation() != null ? input.getTransformation().getId() : null,
                input.getLot() != null ? input.getLot().getId() : null,
                input.getLot() != null ? input.getLot().getLotCode() : null,
                input.getLot() != null && input.getLot().getProduct() != null
                        ? input.getLot().getProduct().getId() : null,
                input.getLot() != null && input.getLot().getProduct() != null
                        ? input.getLot().getProduct().getName() : null,
                input.getQuantityConsumed()
        );
    }
}
