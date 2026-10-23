package com.nexo_chain.modules.transformations.dto;

import com.nexo_chain.modules.transformations.enums.TransformationType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record CreateTransformationDTO(

        @Size(max = 80, message = "Transformation code cannot exceed 80 characters")
        String transformationCode,

        UUID companyId,

        @NotNull(message = "Transformation type is required")
        TransformationType transformationType,

        String description,

        LocalDateTime performedAt,

        @Valid
        List<CreateTransformationInputDTO> inputs,

        @Valid
        List<CreateTransformationOutputDTO> outputs

) {
}
