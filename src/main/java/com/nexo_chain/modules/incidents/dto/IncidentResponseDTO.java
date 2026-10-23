package com.nexo_chain.modules.incidents.dto;

import com.nexo_chain.modules.incidents.entity.IncidentEntity;
import com.nexo_chain.modules.incidents.enums.IncidentSeverity;
import com.nexo_chain.modules.incidents.enums.IncidentStatus;
import com.nexo_chain.modules.incidents.enums.IncidentType;

import java.time.LocalDateTime;
import java.util.UUID;

public record IncidentResponseDTO(
        UUID id,
        String incidentCode,
        UUID companyId,
        String companyName,
        UUID lotId,
        String lotCode,
        UUID shipmentId,
        String shipmentCode,
        UUID receiptId,
        String receiptCode,
        IncidentType incidentType,
        IncidentSeverity severity,
        String description,
        IncidentStatus status,
        Boolean automatic,
        String resolution,
        UUID reportedById,
        String reportedByName,
        UUID resolvedById,
        String resolvedByName,
        LocalDateTime resolvedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static IncidentResponseDTO fromEntity(IncidentEntity incident) {

        return new IncidentResponseDTO(
                incident.getId(),
                incident.getIncidentCode(),
                incident.getCompany() != null ? incident.getCompany().getId() : null,
                incident.getCompany() != null ? incident.getCompany().getName() : null,
                incident.getLot() != null ? incident.getLot().getId() : null,
                incident.getLot() != null ? incident.getLot().getLotCode() : null,
                incident.getShipment() != null ? incident.getShipment().getId() : null,
                incident.getShipment() != null ? incident.getShipment().getShipmentCode() : null,
                incident.getReceipt() != null ? incident.getReceipt().getId() : null,
                incident.getReceipt() != null ? incident.getReceipt().getReceiptCode() : null,
                incident.getIncidentType(),
                incident.getSeverity(),
                incident.getDescription(),
                incident.getStatus(),
                incident.getAutomatic(),
                incident.getResolution(),
                incident.getReportedBy() != null ? incident.getReportedBy().getId() : null,
                incident.getReportedBy() != null ? incident.getReportedBy().getFullName() : null,
                incident.getResolvedBy() != null ? incident.getResolvedBy().getId() : null,
                incident.getResolvedBy() != null ? incident.getResolvedBy().getFullName() : null,
                incident.getResolvedAt(),
                incident.getCreatedAt(),
                incident.getUpdatedAt()
        );
    }
}
