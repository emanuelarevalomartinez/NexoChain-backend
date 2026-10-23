package com.nexo_chain.modules.traceability.dto;

import java.util.UUID;

public record QrTraceabilityResponse(
        String type,
        UUID id,
        String code,
        UUID qrToken,
        TraceabilityResponse lot,
        BoxTraceabilityResponse box,
        PalletTraceabilityResponse pallet
) {
}
