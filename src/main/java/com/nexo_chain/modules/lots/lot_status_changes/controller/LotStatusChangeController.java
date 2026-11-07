package com.nexo_chain.modules.lots.lot_status_changes.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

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

@Tag(name = "Lot Status Changes", description = "History and registration of lot status changes.")
@RestController
@RequestMapping("/lots/{lotId}/status-changes")
@AllArgsConstructor
public class LotStatusChangeController {

    private final LotStatusChangeService lotStatusChangeService;

    @GetMapping
    @Operation(summary = "List lot status changes", description = "List lot status changes. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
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
    @Operation(summary = "Change lot status", description = "Change lot status. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created successfully")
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
