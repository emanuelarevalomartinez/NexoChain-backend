package com.nexo_chain.modules.transformations.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateTransformationInputDTO(

        @NotNull(message = "Lot ID is required")
        UUID lotId,

        @NotNull(message = "Consumed quantity is required")
        @DecimalMin(value = "0.0001", message = "Consumed quantity must be greater than 0")
        BigDecimal quantityConsumed

) {
}
