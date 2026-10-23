package com.nexo_chain.modules.traceability.dto;

import com.nexo_chain.modules.boxes.enums.BoxStatus;
import com.nexo_chain.modules.incidents.enums.IncidentSeverity;
import com.nexo_chain.modules.incidents.enums.IncidentStatus;
import com.nexo_chain.modules.incidents.enums.IncidentType;
import com.nexo_chain.modules.inventory.enums.InventoryMovementType;
import com.nexo_chain.modules.lots.enums.LotQuality;
import com.nexo_chain.modules.lots.enums.LotStatus;
import com.nexo_chain.modules.pallets.enums.PalletStatus;
import com.nexo_chain.modules.shipments.enums.ShipmentStatus;
import com.nexo_chain.modules.transformations.enums.TransformationStatus;
import com.nexo_chain.modules.transformations.enums.TransformationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record TraceabilityResponse(
        UUID lotId,
        String lotCode,
        UUID qrToken,
        UUID productId,
        String productName,
        String productSku,
        UUID originCompanyId,
        String originCompanyName,
        UUID previousCompanyId,
        String previousCompanyName,
        LotStatus status,
        LotQuality quality,
        BigDecimal initialQuantity,
        LocalDate manufactureDate,
        LocalDate expirationDate,
        String imageUrl,
        LocalDateTime createdAt,
        List<InventoryPosition> inventory,
        List<MovementEvent> movements,
        List<StatusChangeEvent> statusChanges,
        List<ShipmentEvent> shipments,
        List<ReceiptEvent> receipts,
        List<TransformationEvent> transformations,
        List<IncidentEvent> incidents,
        List<BoxInfo> boxes,
        List<PalletInfo> pallets,
        List<TimelineEvent> timeline
) {

    public record InventoryPosition(
            UUID companyId,
            String companyName,
            BigDecimal quantityAvailable,
            LocalDateTime updatedAt
    ) {
    }

    public record MovementEvent(
            UUID id,
            InventoryMovementType movementType,
            BigDecimal quantity,
            UUID companyId,
            String companyName,
            UUID shipmentId,
            UUID receiptId,
            UUID transformationId,
            String notes,
            LocalDateTime createdAt
    ) {
    }

    public record StatusChangeEvent(
            UUID id,
            LotStatus fromStatus,
            LotStatus toStatus,
            String reason,
            UUID changedById,
            String changedByName,
            LocalDateTime changedAt
    ) {
    }

    public record ShipmentEvent(
            UUID shipmentItemId,
            UUID shipmentId,
            String shipmentCode,
            ShipmentStatus status,
            UUID originCompanyId,
            String originCompanyName,
            UUID destinationCompanyId,
            String destinationCompanyName,
            BigDecimal quantityDispatched,
            BigDecimal quantityReceived,
            BigDecimal quantityPending,
            LocalDateTime dispatchedAt,
            LocalDateTime createdAt
    ) {
    }

    public record ReceiptEvent(
            UUID receiptItemId,
            UUID receiptId,
            String receiptCode,
            UUID shipmentId,
            String shipmentCode,
            BigDecimal quantityReceived,
            UUID receivedById,
            String receivedByName,
            LocalDateTime receivedAt
    ) {
    }

    public record TransformationEvent(
            UUID transformationId,
            String transformationCode,
            TransformationType transformationType,
            TransformationStatus status,
            String role,
            UUID lotId,
            String lotCode,
            BigDecimal quantity,
            LocalDateTime performedAt
    ) {
    }

    public record IncidentEvent(
            UUID id,
            String incidentCode,
            IncidentType incidentType,
            IncidentSeverity severity,
            IncidentStatus status,
            String description,
            String resolution,
            LocalDateTime createdAt,
            LocalDateTime resolvedAt
    ) {
    }

    public record BoxInfo(
            UUID boxId,
            String boxCode,
            BoxStatus status,
            UUID palletId,
            String palletCode,
            BigDecimal quantityInBox
    ) {
    }

    public record PalletInfo(
            UUID palletId,
            String palletCode,
            PalletStatus status,
            List<BoxInfo> boxes
    ) {
    }

    public record TimelineEvent(
            LocalDateTime occurredAt,
            String type,
            String title,
            String description,
            UUID referenceId,
            Map<String, Object> metadata
    ) {
    }
}
