package com.nexo_chain.modules.lots.lot_status_changes.controller;

import com.nexo_chain.modules.lots.lot_status_changes.dto.CreateLotStatusChangeDTO;
import com.nexo_chain.modules.lots.lot_status_changes.dto.LotStatusChangeResponseDTO;
import com.nexo_chain.modules.lots.lot_status_changes.service.LotStatusChangeService;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/lots/{lotId}/status-changes")
@AllArgsConstructor
public class LotStatusChangeController {

    private final LotStatusChangeService lotStatusChangeService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<LotStatusChangeResponseDTO>>> findStatusChanges(
            @PathVariable UUID lotId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<LotStatusChangeResponseDTO> changes =
                lotStatusChangeService.findStatusChanges(lotId, page, size);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                changes
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<LotStatusChangeResponseDTO>> changeStatus(
            @PathVariable UUID lotId,
            @Valid @RequestBody CreateLotStatusChangeDTO createLotStatusChangeDTO
    ) {

        LotStatusChangeResponseDTO change =
                lotStatusChangeService.changeStatus(lotId, createLotStatusChangeDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Lot status changed successfully",
                change
        );
    }
}
