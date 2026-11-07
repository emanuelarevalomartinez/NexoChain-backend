package com.nexo_chain.modules.boxes.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.nexo_chain.modules.boxes.dto.*;
import com.nexo_chain.modules.boxes.enums.BoxStatus;
import com.nexo_chain.modules.boxes.service.BoxService;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Boxes", description = "Create, list, search, and bulk-update boxes with their lots.")
@RestController
@RequestMapping("/boxes")
@AllArgsConstructor
public class BoxController {

    private final BoxService boxService;

    @PostMapping
    @Operation(summary = "Create box with optional lots", description = "Create box with optional lots. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created successfully")
    public ResponseEntity<ApiResponse<BoxResponseDTO>> createBox(
            @Valid @RequestBody CreateBoxDTO createBoxDTO
    ) {

        BoxResponseDTO box = boxService.createBox(createBoxDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Successfully created box",
                box
        );
    }

    @GetMapping
    @Operation(summary = "List boxes", description = "List boxes. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PageResponse<BoxResponseDTO>>> findAllBoxes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<BoxResponseDTO> boxes = boxService.findAllBoxes(page, size);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, boxes);
    }

    @GetMapping("/search")
    @Operation(summary = "Search boxes", description = "Search boxes. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PageResponse<BoxResponseDTO>>> searchBoxes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "true") boolean ascending,
            @RequestParam(required = true) String searchTerm,
            @RequestParam(required = false) BoxStatus status
    ) {

        BoxSearchParams params = new BoxSearchParams(page, size, ascending, searchTerm, status);
        PageResponse<BoxResponseDTO> boxes = boxService.searchBoxes(params);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, boxes);
    }

    @GetMapping("{id}")
    @Operation(summary = "Get box by ID", description = "Get box by ID. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<BoxResponseDTO>> findBoxById(@PathVariable UUID id) {

        BoxResponseDTO box = boxService.findBoxById(id);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, box);
    }

    @PutMapping("{id}")
    @Operation(summary = "Update box and replace its lots", description = "Update box and replace its lots. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<BoxResponseDTO>> updateBox(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateBoxDTO updateBoxDTO
    ) {

        BoxResponseDTO box = boxService.updateBox(id, updateBoxDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Box updated successfully",
                box
        );
    }

    @DeleteMapping("{id}")
    @Operation(summary = "Delete box", description = "Delete box. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<Boolean>> deleteBoxById(@PathVariable UUID id) {

        boxService.deleteBox(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Successfully delete box",
                null
        );
    }
}
