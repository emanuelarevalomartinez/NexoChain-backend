package com.nexo_chain.modules.transformations.controller;

import com.nexo_chain.modules.transformations.dto.*;
import com.nexo_chain.modules.transformations.enums.TransformationStatus;
import com.nexo_chain.modules.transformations.enums.TransformationType;
import com.nexo_chain.modules.transformations.service.TransformationService;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/transformations")
@AllArgsConstructor
public class TransformationController {

    private final TransformationService transformationService;

    @PostMapping
    public ResponseEntity<ApiResponse<TransformationResponseDTO>> createTransformation(
            @Valid @RequestBody CreateTransformationDTO createTransformationDTO
    ) {

        TransformationResponseDTO transformation =
                transformationService.createTransformation(createTransformationDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Transformation created successfully",
                transformation
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<TransformationResponseDTO>>> findAllTransformations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<TransformationResponseDTO> transformations =
                transformationService.findAllTransformations(page, size);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, transformations);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<TransformationResponseDTO>>> searchTransformations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "false") boolean ascending,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) TransformationType type,
            @RequestParam(required = false) TransformationStatus status
    ) {

        TransformationSearchParams params = new TransformationSearchParams(
                page, size, ascending, searchTerm, type, status
        );

        PageResponse<TransformationResponseDTO> transformations =
                transformationService.searchTransformations(params);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, transformations);
    }

    @GetMapping("/{id}/inputs")
    public ResponseEntity<ApiResponse<List<TransformationInputResponseDTO>>> findInputs(
            @PathVariable UUID id
    ) {

        List<TransformationInputResponseDTO> inputs = transformationService.findInputs(id);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, inputs);
    }

    @GetMapping("/{id}/outputs")
    public ResponseEntity<ApiResponse<List<TransformationOutputResponseDTO>>> findOutputs(
            @PathVariable UUID id
    ) {

        List<TransformationOutputResponseDTO> outputs = transformationService.findOutputs(id);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, outputs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TransformationResponseDTO>> findTransformationById(
            @PathVariable UUID id
    ) {

        TransformationResponseDTO transformation = transformationService.findTransformationById(id);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, transformation);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<TransformationResponseDTO>> cancelTransformation(
            @PathVariable UUID id
    ) {

        TransformationResponseDTO transformation = transformationService.cancelTransformation(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Transformation cancelled successfully",
                transformation
        );
    }
}
