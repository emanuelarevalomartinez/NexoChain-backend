package com.nexo_chain.modules.boxes.controller;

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

@RestController
@RequestMapping("/boxes")
@AllArgsConstructor
public class BoxController {

    private final BoxService boxService;

    @PostMapping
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
    public ResponseEntity<ApiResponse<PageResponse<BoxResponseDTO>>> findAllBoxes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<BoxResponseDTO> boxes = boxService.findAllBoxes(page, size);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, boxes);
    }

    @GetMapping("/search")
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
    public ResponseEntity<ApiResponse<BoxResponseDTO>> findBoxById(@PathVariable UUID id) {

        BoxResponseDTO box = boxService.findBoxById(id);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, box);
    }

    @PutMapping("{id}")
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
    public ResponseEntity<ApiResponse<Boolean>> deleteBoxById(@PathVariable UUID id) {

        boxService.deleteBox(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Successfully delete box",
                null
        );
    }
}
