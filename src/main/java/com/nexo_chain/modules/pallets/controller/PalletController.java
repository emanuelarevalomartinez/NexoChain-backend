package com.nexo_chain.modules.pallets.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.nexo_chain.modules.pallets.dto.*;
import com.nexo_chain.modules.pallets.enums.PalletStatus;
import com.nexo_chain.modules.pallets.service.PalletService;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Pallets", description = "Create, list, search, and bulk-update pallets with their boxes.")
@RestController
@RequestMapping("/pallets")
@AllArgsConstructor
public class PalletController {

    private final PalletService palletService;

    @PostMapping
    @Operation(summary = "Create pallet with optional boxes", description = "Create pallet with optional boxes. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created successfully")
    public ResponseEntity<ApiResponse<PalletResponseDTO>> createPallet(
            @Valid @RequestBody CreatePalletDTO createPalletDTO
    ) {

        PalletResponseDTO pallet = palletService.createPallet(createPalletDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Successfully created pallet",
                pallet
        );
    }

    @GetMapping
    @Operation(summary = "List pallets", description = "List pallets. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PageResponse<PalletResponseDTO>>> findAllPallets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<PalletResponseDTO> pallets = palletService.findAllPallets(page, size);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, pallets);
    }

    @GetMapping("/search")
    @Operation(summary = "Search pallets", description = "Search pallets. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PageResponse<PalletResponseDTO>>> searchPallets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "true") boolean ascending,
            @RequestParam(required = true) String searchTerm,
            @RequestParam(required = false) PalletStatus status
    ) {

        PalletSearchParams params = new PalletSearchParams(page, size, ascending, searchTerm, status);
        PageResponse<PalletResponseDTO> pallets = palletService.searchPallets(params);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, pallets);
    }

    @GetMapping("{id}")
    @Operation(summary = "Get pallet by ID", description = "Get pallet by ID. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PalletResponseDTO>> findPalletById(@PathVariable UUID id) {

        PalletResponseDTO pallet = palletService.findPalletById(id);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, pallet);
    }

    @PutMapping("{id}")
    @Operation(summary = "Update pallet and replace its boxes", description = "Update pallet and replace its boxes. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PalletResponseDTO>> updatePallet(
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePalletDTO updatePalletDTO
    ) {

        PalletResponseDTO pallet = palletService.updatePallet(id, updatePalletDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Pallet updated successfully",
                pallet
        );
    }

    @DeleteMapping("{id}")
    @Operation(summary = "Delete pallet", description = "Delete pallet. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<Boolean>> deletePalletById(@PathVariable UUID id) {

        palletService.deletePallet(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Successfully delete pallet",
                null
        );
    }
}
