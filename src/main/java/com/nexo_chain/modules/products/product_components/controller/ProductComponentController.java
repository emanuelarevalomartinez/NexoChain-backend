package com.nexo_chain.modules.products.product_components.controller;

import com.nexo_chain.modules.products.product_components.dto.*;
import com.nexo_chain.modules.products.product_components.service.ProductComponentService;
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
