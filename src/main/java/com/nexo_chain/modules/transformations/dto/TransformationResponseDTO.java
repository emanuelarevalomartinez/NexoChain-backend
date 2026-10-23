package com.nexo_chain.modules.transformations.dto;

import com.nexo_chain.modules.transformations.entity.TransformationEntity;
import com.nexo_chain.modules.transformations.enums.TransformationStatus;
import com.nexo_chain.modules.transformations.enums.TransformationType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record TransformationResponseDTO(
        UUID id,
        String transformationCode,
        UUID companyId,
        String companyName,
        TransformationType transformationType,
        String description,
        TransformationStatus status,
        LocalDateTime performedAt,
        UUID performedById,
        String performedByName,
        LocalDateTime createdAt,
        List<TransformationInputResponseDTO> inputs,
        List<TransformationOutputResponseDTO> outputs
) {

    public static TransformationResponseDTO fromEntity(
            TransformationEntity transformation,
            List<TransformationInputResponseDTO> inputs,
            List<TransformationOutputResponseDTO> outputs
    ) {

        return new TransformationResponseDTO(
                transformation.getId(),
                transformation.getTransformationCode(),
                transformation.getCompany() != null ? transformation.getCompany().getId() : null,
                transformation.getCompany() != null ? transformation.getCompany().getName() : null,
                transformation.getTransformationType(),
                transformation.getDescription(),
                transformation.getStatus(),
                transformation.getPerformedAt(),
                transformation.getPerformedBy() != null ? transformation.getPerformedBy().getId() : null,
                transformation.getPerformedBy() != null ? transformation.getPerformedBy().getFullName() : null,
                transformation.getCreatedAt(),
                inputs,
                outputs
        );
    }
}
