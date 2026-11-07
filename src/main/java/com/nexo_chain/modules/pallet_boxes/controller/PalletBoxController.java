package com.nexo_chain.modules.pallet_boxes.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.nexo_chain.modules.pallet_boxes.dto.AssignBoxToPalletDTO;
import com.nexo_chain.modules.pallet_boxes.dto.PalletBoxResponseDTO;
import com.nexo_chain.modules.pallet_boxes.service.PalletBoxService;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Pallet Boxes", description = "Assign and query boxes within pallets.")
@RestController
@RequestMapping("/pallet-boxes")
@AllArgsConstructor
public class PalletBoxController {

    private final PalletBoxService palletBoxService;

    @PostMapping
    @Operation(summary = "Assign box to pallet", description = "Assign box to pallet. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created successfully")
    public ResponseEntity<ApiResponse<PalletBoxResponseDTO>> assignBoxToPallet(
            @Valid @RequestBody AssignBoxToPalletDTO assignBoxToPalletDTO
    ) {

        PalletBoxResponseDTO palletBox = palletBoxService.assignBoxToPallet(assignBoxToPalletDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Box assigned to pallet successfully",
                palletBox
        );
    }

    @GetMapping("/boxes/{boxId}")
    @Operation(summary = "Get pallet for a box", description = "Get pallet for a box. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PalletBoxResponseDTO>> findPalletBoxByBoxId(
            @PathVariable UUID boxId
    ) {

        PalletBoxResponseDTO palletBox = palletBoxService.findPalletBoxByBoxId(boxId);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, palletBox);
    }

    @GetMapping("/pallets/{palletId}")
    @Operation(summary = "List boxes in a pallet", description = "List boxes in a pallet. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<List<PalletBoxResponseDTO>>> findBoxesByPalletId(
            @PathVariable UUID palletId
    ) {

        List<PalletBoxResponseDTO> boxes = palletBoxService.findBoxesByPalletId(palletId);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, boxes);
    }

    @DeleteMapping("/boxes/{boxId}")
    @Operation(summary = "Remove box from pallet", description = "Remove box from pallet. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<Boolean>> removeBoxFromPallet(@PathVariable UUID boxId) {

        palletBoxService.removeBoxFromPallet(boxId);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Box removed from pallet successfully",
                null
        );
    }
}
