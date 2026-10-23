package com.nexo_chain.modules.transformations.dto;

import com.nexo_chain.modules.lots.enums.LotQuality;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateTransformationOutputDTO(

        @NotNull(message = "Product ID is required")
        UUID productId,

        @NotBlank(message = "Output lot code is required")
        @Size(max = 100, message = "Output lot code cannot exceed 100 characters")
        String lotCode,

        @NotNull(message = "Produced quantity is required")
        @DecimalMin(value = "0.0001", message = "Produced quantity must be greater than 0")
        BigDecimal quantityProduced,

        LotQuality quality,

        LocalDate manufactureDate,

        LocalDate expirationDate

) {
}
