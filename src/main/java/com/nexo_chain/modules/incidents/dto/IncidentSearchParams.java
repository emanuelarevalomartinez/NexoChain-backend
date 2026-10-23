package com.nexo_chain.modules.incidents.dto;

import com.nexo_chain.modules.incidents.enums.IncidentSeverity;
import com.nexo_chain.modules.incidents.enums.IncidentStatus;
import com.nexo_chain.modules.incidents.enums.IncidentType;

import java.util.UUID;

public record IncidentSearchParams(
        int page,
        int size,
        boolean ascending,
        String searchTerm,
        IncidentStatus status,
        IncidentSeverity severity,
        IncidentType type,
        UUID lotId,
        UUID shipmentId
) {
}
