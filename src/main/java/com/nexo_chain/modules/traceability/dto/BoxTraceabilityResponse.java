package com.nexo_chain.modules.traceability.dto;

import com.nexo_chain.modules.boxes.enums.BoxStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record BoxTraceabilityResponse(
        UUID boxId,
        String boxCode,
        BoxStatus status,
        UUID qrToken,
        UUID companyId,
        String companyName,
        TraceabilityResponse.PalletInfo pallet,
        List<TraceabilityResponse> lots,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
