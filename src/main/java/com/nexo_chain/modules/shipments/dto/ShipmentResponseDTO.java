package com.nexo_chain.modules.shipments.dto;

import com.nexo_chain.modules.shipments.entity.ShipmentEntity;
import com.nexo_chain.modules.shipments.enums.ShipmentStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ShipmentResponseDTO(
        UUID id,
        String shipmentCode,
        UUID originCompanyId,
        String originCompanyName,
        UUID previousCompanyId,
        String previousCompanyName,
        UUID destinationCompanyId,
        String destinationCompanyName,
        ShipmentStatus status,
        String notes,
        UUID createdById,
        String createdByName,
        UUID dispatchedById,
        String dispatchedByName,
        LocalDateTime dispatchedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<ShipmentItemResponseDTO> items
) {

    public static ShipmentResponseDTO fromEntity(ShipmentEntity shipment, List<ShipmentItemResponseDTO> items) {

        return new ShipmentResponseDTO(
                shipment.getId(),
                shipment.getShipmentCode(),
                shipment.getOriginCompany() != null ? shipment.getOriginCompany().getId() : null,
                shipment.getOriginCompany() != null ? shipment.getOriginCompany().getName() : null,
                shipment.getPreviousCompany() != null ? shipment.getPreviousCompany().getId() : null,
                shipment.getPreviousCompany() != null ? shipment.getPreviousCompany().getName() : null,
                shipment.getDestinationCompany() != null ? shipment.getDestinationCompany().getId() : null,
                shipment.getDestinationCompany() != null ? shipment.getDestinationCompany().getName() : null,
                shipment.getStatus(),
                shipment.getNotes(),
                shipment.getCreatedBy() != null ? shipment.getCreatedBy().getId() : null,
                shipment.getCreatedBy() != null ? shipment.getCreatedBy().getFullName() : null,
                shipment.getDispatchedBy() != null ? shipment.getDispatchedBy().getId() : null,
                shipment.getDispatchedBy() != null ? shipment.getDispatchedBy().getFullName() : null,
                shipment.getDispatchedAt(),
                shipment.getCreatedAt(),
                shipment.getUpdatedAt(),
                items
        );
    }
}
