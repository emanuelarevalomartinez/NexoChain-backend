package com.nexo_chain.modules.incidents.dto;

import com.nexo_chain.modules.incidents.enums.IncidentSeverity;
import com.nexo_chain.modules.incidents.enums.IncidentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateIncidentDTO(

        @Size(max = 80, message = "Incident code cannot exceed 80 characters")
        String incidentCode,

        UUID companyId,

        UUID lotId,

        UUID shipmentId,

        UUID receiptId,

        @NotNull(message = "Incident type is required")
        IncidentType incidentType,

        @NotNull(message = "Severity is required")
        IncidentSeverity severity,

        @NotBlank(message = "Description is required")
        String description

) {
}
