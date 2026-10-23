package com.nexo_chain.modules.traceability.service;

import com.nexo_chain.modules.traceability.dto.BoxTraceabilityResponse;
import com.nexo_chain.modules.traceability.dto.PalletTraceabilityResponse;
import com.nexo_chain.modules.traceability.dto.QrTraceabilityResponse;
import com.nexo_chain.modules.traceability.dto.TraceabilityResponse;

import java.util.UUID;

public interface TraceabilityService {

    TraceabilityResponse getLotTraceability(UUID lotId);

    BoxTraceabilityResponse getBoxTraceability(UUID boxId);

    PalletTraceabilityResponse getPalletTraceability(UUID palletId);

    QrTraceabilityResponse resolveQr(UUID qrToken);
}
