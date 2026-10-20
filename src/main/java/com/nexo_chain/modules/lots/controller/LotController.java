package com.nexo_chain.modules.lots.controller;

import com.nexo_chain.modules.lots.dto.*;
import com.nexo_chain.modules.lots.enums.LotQuality;
import com.nexo_chain.modules.lots.enums.LotStatus;
import com.nexo_chain.modules.lots.service.LotService;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/lots")
@AllArgsConstructor
public class LotController {

    private final LotService lotService;

    @PostMapping
    public ResponseEntity<ApiResponse<LotResponseDTO>> createLot(
            @Valid @RequestBody CreateLotDTO createLotDTO
    ) {

        LotResponseDTO lot = lotService.createLot(createLotDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Successfully created lot",
                lot
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<LotResponseDTO>>> findAllLots(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<LotResponseDTO> lots = lotService.findAllLots(page, size);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                lots
        );
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<LotResponseDTO>>> searchLots(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "true") boolean ascending,
            @RequestParam(required = true) String searchTerm,
            @RequestParam(required = false) LotStatus status,
            @RequestParam(required = false) LotQuality quality,
            @RequestParam(required = false) UUID productId
    ) {

        LotSearchParams params = new LotSearchParams(
                page, size, ascending, searchTerm, status, quality, productId
        );

        PageResponse<LotResponseDTO> lots = lotService.searchLots(params);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                lots
        );
    }

    @GetMapping("{id}/image")
    public ResponseEntity<Resource> findLotImage(@PathVariable UUID id) {

        Resource image = lotService.loadLotImage(id);
        MediaType mediaType = MediaTypeFactory.getMediaType(image)
                .orElse(MediaType.APPLICATION_OCTET_STREAM);

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(image);
    }

    @PostMapping(value = "{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<LotResponseDTO>> uploadLotImage(
            @PathVariable UUID id,
            @RequestPart("file") MultipartFile file
    ) {

        LotResponseDTO lot = lotService.uploadLotImage(id, file);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Lot image uploaded successfully",
                lot
        );
    }

    @DeleteMapping("{id}/image")
    public ResponseEntity<ApiResponse<LotResponseDTO>> deleteLotImage(@PathVariable UUID id) {

        LotResponseDTO lot = lotService.deleteLotImage(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Lot image deleted successfully",
                lot
        );
    }

    @GetMapping("{id}")
    public ResponseEntity<ApiResponse<LotResponseDTO>> findLotById(@PathVariable UUID id) {

        LotResponseDTO lot = lotService.findLotById(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                lot
        );
    }

    @PutMapping("{id}")
    public ResponseEntity<ApiResponse<LotResponseDTO>> updateLot(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateLotDTO updateLotDTO
    ) {

        LotResponseDTO lotUpdated = lotService.updateLot(id, updateLotDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Lot updated successfully",
                lotUpdated
        );
    }

    @DeleteMapping("{id}")
    public ResponseEntity<ApiResponse<Boolean>> deleteLotById(@PathVariable UUID id) {

        lotService.deleteLot(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Successfully delete lot",
                null
        );
    }
}
