package com.nexo_chain.modules.traceability.controller;

import com.nexo_chain.modules.traceability.dto.BoxTraceabilityResponse;
import com.nexo_chain.modules.traceability.dto.PalletTraceabilityResponse;
import com.nexo_chain.modules.traceability.dto.QrTraceabilityResponse;
import com.nexo_chain.modules.traceability.dto.TraceabilityResponse;
import com.nexo_chain.modules.traceability.service.TraceabilityService;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/traceability")
@AllArgsConstructor
public class TraceabilityController {

    private final TraceabilityService traceabilityService;

    @GetMapping("/lots/{lotId}")
    public ResponseEntity<ApiResponse<TraceabilityResponse>> getLotTraceability(
            @PathVariable UUID lotId
    ) {

        TraceabilityResponse traceability = traceabilityService.getLotTraceability(lotId);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, traceability);
    }

    @GetMapping("/boxes/{boxId}")
    public ResponseEntity<ApiResponse<BoxTraceabilityResponse>> getBoxTraceability(
            @PathVariable UUID boxId
    ) {

        BoxTraceabilityResponse traceability = traceabilityService.getBoxTraceability(boxId);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, traceability);
    }

    @GetMapping("/pallets/{palletId}")
    public ResponseEntity<ApiResponse<PalletTraceabilityResponse>> getPalletTraceability(
            @PathVariable UUID palletId
    ) {

        PalletTraceabilityResponse traceability = traceabilityService.getPalletTraceability(palletId);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, traceability);
    }

    @GetMapping("/qr/{qrToken}")
    public ResponseEntity<ApiResponse<QrTraceabilityResponse>> resolveQr(
            @PathVariable UUID qrToken
    ) {

        QrTraceabilityResponse traceability = traceabilityService.resolveQr(qrToken);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, traceability);
    }
}
