package com.nexo_chain.modules.shipments.dto;

import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UpdateShipmentDTO(

        @Size(max = 80, message = "Shipment code cannot exceed 80 characters")
        String shipmentCode,

        UUID previousCompanyId,

        UUID destinationCompanyId,

        String notes

) {
}
