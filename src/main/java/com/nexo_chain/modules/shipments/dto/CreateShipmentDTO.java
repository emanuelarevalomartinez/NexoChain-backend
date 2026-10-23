package com.nexo_chain.modules.shipments.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CreateShipmentDTO(

        @Size(max = 80, message = "Shipment code cannot exceed 80 characters")
        String shipmentCode,

        @NotNull(message = "Origin company ID is required")
        UUID originCompanyId,

        UUID previousCompanyId,

        @NotNull(message = "Destination company ID is required")
        UUID destinationCompanyId,

        String notes,

        @Valid
        List<CreateShipmentItemDTO> items

) {
}
