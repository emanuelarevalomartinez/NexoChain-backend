package com.nexo_chain.modules.receipts.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateReceiptItemDTO(

        @NotNull(message = "Shipment item ID is required")
        UUID shipmentItemId,

        @NotNull(message = "Received quantity is required")
        @DecimalMin(value = "0.0", inclusive = true, message = "Received quantity cannot be negative")
        BigDecimal quantityReceived,

        String notes

) {
}
