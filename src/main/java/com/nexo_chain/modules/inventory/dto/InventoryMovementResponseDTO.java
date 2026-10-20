package com.nexo_chain.modules.inventory.dto;

import com.nexo_chain.modules.inventory.entity.InventoryMovementEntity;
import com.nexo_chain.modules.inventory.enums.InventoryMovementType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record InventoryMovementResponseDTO(
        UUID id,
        UUID companyId,
        UUID lotId,
        String lotCode,
        InventoryMovementType movementType,
        BigDecimal quantity,
        UUID shipmentId,
        UUID receiptId,
        UUID transformationId,
        String notes,
        UUID createdById,
        LocalDateTime createdAt
) {

    public static InventoryMovementResponseDTO fromEntity(InventoryMovementEntity movement) {

        return new InventoryMovementResponseDTO(
                movement.getId(),
                movement.getCompany() != null ? movement.getCompany().getId() : null,
                movement.getLot() != null ? movement.getLot().getId() : null,
                movement.getLot() != null ? movement.getLot().getLotCode() : null,
                movement.getMovementType(),
                movement.getQuantity(),
                movement.getShipmentId(),
                movement.getReceiptId(),
                movement.getTransformationId(),
                movement.getNotes(),
                movement.getCreatedBy() != null ? movement.getCreatedBy().getId() : null,
                movement.getCreatedAt()
        );
    }
}
