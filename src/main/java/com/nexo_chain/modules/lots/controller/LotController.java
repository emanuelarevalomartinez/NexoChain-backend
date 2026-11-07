package com.nexo_chain.modules.lots.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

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

@Tag(name = "Lots", description = "Manage lots, initial inventory, images, and QR codes.")
@RestController
@RequestMapping("/lots")
@AllArgsConstructor
public class LotController {

    private final LotService lotService;

    @PostMapping
    @Operation(summary = "Create lot", description = "Create lot. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created successfully")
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
    @Operation(summary = "List lots", description = "List lots. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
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
    @Operation(summary = "Search lots", description = "Search lots. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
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
    @Operation(summary = "Get lot image", description = "Get lot image. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<Resource> findLotImage(@PathVariable UUID id) {

        Resource image = lotService.loadLotImage(id);
        MediaType mediaType = MediaTypeFactory.getMediaType(image)
                .orElse(MediaType.APPLICATION_OCTET_STREAM);

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(image);
    }

    @PostMapping(value = "{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload lot image", description = "Upload lot image. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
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
    @Operation(summary = "Delete lot image", description = "Delete lot image. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<LotResponseDTO>> deleteLotImage(@PathVariable UUID id) {

        LotResponseDTO lot = lotService.deleteLotImage(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Lot image deleted successfully",
                lot
        );
    }

    @GetMapping("{id}")
    @Operation(summary = "Get lot by ID", description = "Get lot by ID. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<LotResponseDTO>> findLotById(@PathVariable UUID id) {

        LotResponseDTO lot = lotService.findLotById(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                lot
        );
    }

    @PutMapping("{id}")
    @Operation(summary = "Update lot", description = "Update lot. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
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
    @Operation(summary = "Delete lot", description = "Delete lot. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<Boolean>> deleteLotById(@PathVariable UUID id) {

        lotService.deleteLot(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Successfully delete lot",
                null
        );
    }
}
