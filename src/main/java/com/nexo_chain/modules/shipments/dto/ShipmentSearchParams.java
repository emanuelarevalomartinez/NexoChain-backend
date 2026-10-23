package com.nexo_chain.modules.shipments.dto;

import com.nexo_chain.modules.shipments.enums.ShipmentStatus;

import java.util.UUID;

public record ShipmentSearchParams(
        int page,
        int size,
        boolean ascending,
        String searchTerm,
        ShipmentStatus status,
        UUID originCompanyId,
        UUID destinationCompanyId
) {
}
