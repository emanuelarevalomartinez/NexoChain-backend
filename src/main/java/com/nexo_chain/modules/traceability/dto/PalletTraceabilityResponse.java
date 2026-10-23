package com.nexo_chain.modules.traceability.dto;

import com.nexo_chain.modules.pallets.enums.PalletStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PalletTraceabilityResponse(
        UUID palletId,
        String palletCode,
        PalletStatus status,
        UUID qrToken,
        UUID companyId,
        String companyName,
        List<BoxTraceabilityResponse> boxes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
