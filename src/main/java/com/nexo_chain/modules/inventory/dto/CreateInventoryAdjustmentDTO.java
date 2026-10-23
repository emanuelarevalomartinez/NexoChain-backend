package com.nexo_chain.modules.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateInventoryAdjustmentDTO(

        UUID companyId,

        @NotNull(message = "Lot ID is required")
        UUID lotId,

        @NotNull(message = "Quantity is required")
        BigDecimal quantity,

        @NotBlank(message = "Notes are required for an adjustment")
        String notes

) {
}
