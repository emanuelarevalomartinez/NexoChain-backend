package com.nexo_chain.modules.pallet_boxes.controller;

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

@RestController
@RequestMapping("/pallet-boxes")
@AllArgsConstructor
public class PalletBoxController {

    private final PalletBoxService palletBoxService;

    @PostMapping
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
    public ResponseEntity<ApiResponse<PalletBoxResponseDTO>> findPalletBoxByBoxId(
            @PathVariable UUID boxId
    ) {

        PalletBoxResponseDTO palletBox = palletBoxService.findPalletBoxByBoxId(boxId);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, palletBox);
    }

    @GetMapping("/pallets/{palletId}")
    public ResponseEntity<ApiResponse<List<PalletBoxResponseDTO>>> findBoxesByPalletId(
            @PathVariable UUID palletId
    ) {

        List<PalletBoxResponseDTO> boxes = palletBoxService.findBoxesByPalletId(palletId);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, boxes);
    }

    @DeleteMapping("/boxes/{boxId}")
    public ResponseEntity<ApiResponse<Boolean>> removeBoxFromPallet(@PathVariable UUID boxId) {

        palletBoxService.removeBoxFromPallet(boxId);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Box removed from pallet successfully",
                null
        );
    }
}
