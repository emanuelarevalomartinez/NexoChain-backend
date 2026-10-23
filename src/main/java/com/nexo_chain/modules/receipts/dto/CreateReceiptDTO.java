package com.nexo_chain.modules.receipts.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record CreateReceiptDTO(

        @Size(max = 80, message = "Receipt code cannot exceed 80 characters")
        String receiptCode,

        @NotNull(message = "Shipment ID is required")
        UUID shipmentId,

        LocalDateTime receivedAt,

        Boolean finalReceipt,

        String notes,

        @Valid
        List<CreateReceiptItemDTO> items

) {
}
