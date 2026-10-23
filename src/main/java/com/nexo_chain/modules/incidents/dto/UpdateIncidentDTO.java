package com.nexo_chain.modules.incidents.dto;

import com.nexo_chain.modules.incidents.enums.IncidentSeverity;
import com.nexo_chain.modules.incidents.enums.IncidentStatus;

public record UpdateIncidentDTO(

        IncidentSeverity severity,

        IncidentStatus status,

        String description,

        String resolution

) {
}
