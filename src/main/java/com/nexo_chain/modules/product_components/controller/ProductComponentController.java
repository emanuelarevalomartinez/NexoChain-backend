package com.nexo_chain.modules.product_components.controller;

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

@RestController
@RequestMapping("/product-components")
@AllArgsConstructor
public class ProductComponentController {

    private final ProductComponentService productComponentService;

    @PostMapping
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
    public ResponseEntity<ApiResponse<ProductComponentResponseDTO>> findProductComponentById(@PathVariable UUID id) {

        ProductComponentResponseDTO component = productComponentService.findProductComponentById(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                component
        );
    }

    @PutMapping("{id}")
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
    public ResponseEntity<ApiResponse<Boolean>> deleteProductComponentById(@PathVariable UUID id) {

        productComponentService.deleteProductComponent(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Successfully delete product component",
                null
        );
    }
}
