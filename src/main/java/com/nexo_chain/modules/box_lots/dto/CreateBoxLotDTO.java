package com.nexo_chain.modules.box_lots.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateBoxLotDTO(

        @NotNull(message = "Box ID is required")
        UUID boxId,

        @NotNull(message = "Lot ID is required")
        UUID lotId,

        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.0001", message = "Quantity must be greater than 0")
        BigDecimal quantity

) {
}
