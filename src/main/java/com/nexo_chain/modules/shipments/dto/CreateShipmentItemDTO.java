package com.nexo_chain.modules.shipments.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateShipmentItemDTO(

        @NotNull(message = "Lot ID is required")
        UUID lotId,

        @NotNull(message = "Dispatched quantity is required")
        @DecimalMin(value = "0.0001", message = "Dispatched quantity must be greater than 0")
        BigDecimal quantityDispatched

) {
}
