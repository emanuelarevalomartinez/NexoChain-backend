package com.nexo_chain.modules.products.controller;

import com.nexo_chain.modules.products.dto.*;
import com.nexo_chain.modules.products.service.ProductService;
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
@RequestMapping("/products")
@AllArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponseDTO>> createProduct(
            @Valid @RequestBody CreateProductDTO createProductDTO
    ) {

        ProductResponseDTO product = productService.createProduct(createProductDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Successfully created product",
                product
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ProductResponseDTO>>> findAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<ProductResponseDTO> products = productService.findAllProducts(page, size);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                products
        );
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponseDTO>>> searchProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "true") boolean ascending,
            @RequestParam(required = true) String searchTerm,
            @RequestParam(required = false) UUID categoryId
    ) {

        ProductSearchParams params = new ProductSearchParams(page, size, ascending, searchTerm, categoryId);

        PageResponse<ProductResponseDTO> products = productService.searchProducts(params);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                products
        );
    }

    @GetMapping("{id}/image")
    public ResponseEntity<Resource> findProductImage(@PathVariable UUID id) {

        Resource image = productService.loadProductImage(id);
        MediaType mediaType = MediaTypeFactory.getMediaType(image)
                .orElse(MediaType.APPLICATION_OCTET_STREAM);

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(image);
    }

    @PostMapping(value = "{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ProductResponseDTO>> uploadProductImage(
            @PathVariable UUID id,
            @RequestPart("file") MultipartFile file
    ) {

        ProductResponseDTO product = productService.uploadProductImage(id, file);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Product image uploaded successfully",
                product
        );
    }

    @DeleteMapping("{id}/image")
    public ResponseEntity<ApiResponse<ProductResponseDTO>> deleteProductImage(@PathVariable UUID id) {

        ProductResponseDTO product = productService.deleteProductImage(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Product image deleted successfully",
                product
        );
    }

    @GetMapping("{id}")
    public ResponseEntity<ApiResponse<ProductResponseDTO>> findProductById(@PathVariable UUID id) {

        ProductResponseDTO product = productService.findProductById(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                product
        );
    }

    @PutMapping("{id}")
    public ResponseEntity<ApiResponse<ProductResponseDTO>> updateProduct(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProductDTO updateProductDTO
    ) {

        ProductResponseDTO productUpdated = productService.updateProduct(id, updateProductDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Product updated successfully",
                productUpdated
        );
    }

    @DeleteMapping("{id}")
    public ResponseEntity<ApiResponse<Boolean>> deleteProductById(@PathVariable UUID id) {

        productService.deleteProduct(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Successfully delete product",
                null
        );
    }
}