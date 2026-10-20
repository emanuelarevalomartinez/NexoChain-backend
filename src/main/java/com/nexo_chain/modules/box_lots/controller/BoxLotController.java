package com.nexo_chain.modules.box_lots.controller;

import com.nexo_chain.modules.box_lots.dto.BoxLotResponseDTO;
import com.nexo_chain.modules.box_lots.dto.CreateBoxLotDTO;
import com.nexo_chain.modules.box_lots.dto.UpdateBoxLotDTO;
import com.nexo_chain.modules.box_lots.service.BoxLotService;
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
@RequestMapping("/box-lots")
@AllArgsConstructor
public class BoxLotController {

    private final BoxLotService boxLotService;

    @PostMapping
    public ResponseEntity<ApiResponse<BoxLotResponseDTO>> createBoxLot(
            @Valid @RequestBody CreateBoxLotDTO createBoxLotDTO
    ) {

        BoxLotResponseDTO boxLot = boxLotService.createBoxLot(createBoxLotDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Lot assigned to box successfully",
                boxLot
        );
    }

    @GetMapping("/boxes/{boxId}")
    public ResponseEntity<ApiResponse<List<BoxLotResponseDTO>>> findLotsByBoxId(
            @PathVariable UUID boxId
    ) {

        List<BoxLotResponseDTO> boxLots = boxLotService.findLotsByBoxId(boxId);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, boxLots);
    }

    @GetMapping("/lots/{lotId}")
    public ResponseEntity<ApiResponse<List<BoxLotResponseDTO>>> findBoxesByLotId(
            @PathVariable UUID lotId
    ) {

        List<BoxLotResponseDTO> boxLots = boxLotService.findBoxesByLotId(lotId);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, boxLots);
    }

    @PutMapping("/boxes/{boxId}/lots/{lotId}")
    public ResponseEntity<ApiResponse<BoxLotResponseDTO>> updateBoxLot(
            @PathVariable UUID boxId,
            @PathVariable UUID lotId,
            @Valid @RequestBody UpdateBoxLotDTO updateBoxLotDTO
    ) {

        BoxLotResponseDTO boxLot = boxLotService.updateBoxLot(boxId, lotId, updateBoxLotDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Box lot updated successfully",
                boxLot
        );
    }

    @DeleteMapping("/boxes/{boxId}/lots/{lotId}")
    public ResponseEntity<ApiResponse<Boolean>> deleteBoxLot(
            @PathVariable UUID boxId,
            @PathVariable UUID lotId
    ) {

        boxLotService.deleteBoxLot(boxId, lotId);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Lot removed from box successfully",
                null
        );
    }
}
