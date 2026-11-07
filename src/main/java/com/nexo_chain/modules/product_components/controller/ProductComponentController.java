package com.nexo_chain.modules.product_components.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.nexo_chain.modules.product_components.dto.*;
import com.nexo_chain.modules.product_components.service.ProductComponentService;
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

@Tag(name = "Product Components", description = "Product recipes and components, including bulk creation.")
@RestController
@RequestMapping("/product-components")
@AllArgsConstructor
public class ProductComponentController {

    private final ProductComponentService productComponentService;

    @PostMapping
    @Operation(summary = "Create product component", description = "Create product component. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created successfully")
    public ResponseEntity<ApiResponse<ProductComponentResponseDTO>> createProductComponent(
            @Valid @RequestBody CreateProductComponentDTO createProductComponentDTO
    ) {

        ProductComponentResponseDTO component = productComponentService.createProductComponent(createProductComponentDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Successfully created product component",
                component
        );
    }

    @PostMapping("/bulk")
    @Operation(summary = "Create product components in bulk", description = "Create product components in bulk. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created successfully")
    public ResponseEntity<ApiResponse<List<ProductComponentResponseDTO>>> createProductComponents(
            @Valid @RequestBody ProductComponentsBulkDTO productComponentsBulkDTO
    ) {

        List<ProductComponentResponseDTO> components =
                productComponentService.createProductComponents(productComponentsBulkDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Successfully created product components",
                components
        );
    }

    @PutMapping("/bulk")
    @Operation(summary = "Replace product components in bulk", description = "Replace product components in bulk. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<List<ProductComponentResponseDTO>>> replaceProductComponents(
            @Valid @RequestBody ProductComponentsBulkDTO productComponentsBulkDTO
    ) {

        List<ProductComponentResponseDTO> components =
                productComponentService.replaceProductComponents(productComponentsBulkDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Product components replaced successfully",
                components
        );
    }

    @GetMapping("/by-product/{productId}")
    @Operation(summary = "List components of a product", description = "List components of a product. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<List<ProductComponentResponseDTO>>> findProductComponentsByProduct(
            @PathVariable UUID productId
    ) {

        List<ProductComponentResponseDTO> components =
                productComponentService.findProductComponentsByProduct(productId);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                components
        );
    }

    @GetMapping
    @Operation(summary = "List product components", description = "List product components. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PageResponse<ProductComponentResponseDTO>>> findAllProductComponents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<ProductComponentResponseDTO> components = productComponentService.findAllProductComponents(page, size);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                components
        );
    }

    @GetMapping("/search")
    @Operation(summary = "Search product components", description = "Search product components. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PageResponse<ProductComponentResponseDTO>>> searchProductComponents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "true") boolean ascending,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) UUID productId,
            @RequestParam(required = false) Boolean active
    ) {

        ProductComponentSearchParams params =
                new ProductComponentSearchParams(page, size, ascending, searchTerm, productId, active);

        PageResponse<ProductComponentResponseDTO> components =
                productComponentService.searchProductComponents(params);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                components
        );
    }

    @GetMapping("{id}")
    @Operation(summary = "Get product component by ID", description = "Get product component by ID. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<ProductComponentResponseDTO>> findProductComponentById(@PathVariable UUID id) {

        ProductComponentResponseDTO component = productComponentService.findProductComponentById(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                component
        );
    }

    @PutMapping("{id}")
    @Operation(summary = "Update product component", description = "Update product component. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<ProductComponentResponseDTO>> updateProductComponent(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProductComponentDTO updateProductComponentDTO
    ) {

        ProductComponentResponseDTO componentUpdated = productComponentService.updateProductComponent(id, updateProductComponentDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Product component updated successfully",
                componentUpdated
        );
    }

    @DeleteMapping("{id}")
    @Operation(summary = "Delete product component", description = "Delete product component. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<Boolean>> deleteProductComponentById(@PathVariable UUID id) {

        productComponentService.deleteProductComponent(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Successfully delete product component",
                null
        );
    }
}
