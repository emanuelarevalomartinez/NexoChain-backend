package com.nexo_chain.modules.categories.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.nexo_chain.modules.categories.dto.*;
import com.nexo_chain.modules.categories.service.CategoryService;
import com.nexo_chain.modules.products.dto.ProductResponseDTO;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Tag(name = "Categories", description = "Company-scoped categories, associated products, and images.")
@RestController
@RequestMapping("/categories")
@AllArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    @Operation(summary = "Create category", description = "Create category. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created successfully")
    public ResponseEntity<ApiResponse<CategoryResponseDTO>> createCategory(
            @Valid @RequestBody CreateCategoryDTO createCategoryDTO
    ) {

        CategoryResponseDTO category = categoryService.createCategory(createCategoryDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Successfully created category",
                category
        );
    }

    @GetMapping
    @Operation(summary = "List categories", description = "List categories. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PageResponse<CategoryResponseDTO>>> findAllCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<CategoryResponseDTO> categories = categoryService.findAllCategories(page, size);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                categories
        );
    }

    @GetMapping("/search")
    @Operation(summary = "Search categories", description = "Search categories. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PageResponse<CategoryResponseDTO>>> searchCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "true") boolean ascending,
            @RequestParam(required = true) String searchTerm
    ) {

        CategorySearchParams params = new CategorySearchParams(page, size, ascending, searchTerm);

        PageResponse<CategoryResponseDTO> categories = categoryService.searchCategories(params);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                categories
        );
    }

    @GetMapping("{id}/products")
    @Operation(summary = "List products in a category", description = "List products in a category. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponseDTO>>> findProductsByCategory(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "true") boolean ascending,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) Boolean active
    ) {

        PageResponse<ProductResponseDTO> products = categoryService.findProductsByCategory(
                id, page, size, ascending, searchTerm, active
        );

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                products
        );
    }

    @GetMapping("{id}/image")
    @Operation(summary = "Get category image", description = "Get category image. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<Resource> findCategoryImage(@PathVariable UUID id) {

        Resource image = categoryService.loadCategoryImage(id);
        MediaType mediaType = MediaTypeFactory.getMediaType(image)
                .orElse(MediaType.APPLICATION_OCTET_STREAM);

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(image);
    }

    @PostMapping(value = "{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload category image", description = "Upload category image. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<CategoryResponseDTO>> uploadCategoryImage(
            @PathVariable UUID id,
            @RequestPart("file") MultipartFile file
    ) {

        CategoryResponseDTO category = categoryService.uploadCategoryImage(id, file);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Category image uploaded successfully",
                category
        );
    }

    @DeleteMapping("{id}/image")
    @Operation(summary = "Delete category image", description = "Delete category image. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<CategoryResponseDTO>> deleteCategoryImage(@PathVariable UUID id) {

        CategoryResponseDTO category = categoryService.deleteCategoryImage(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Category image deleted successfully",
                category
        );
    }

    @GetMapping("{id}")
    @Operation(summary = "Get category by ID", description = "Get category by ID. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<CategoryResponseDTO>> findCategoryById(@PathVariable UUID id) {

        CategoryResponseDTO category = categoryService.findCategoryById(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                category
        );
    }

    @PutMapping("{id}")
    @Operation(summary = "Update category", description = "Update category. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<CategoryResponseDTO>> updateCategory(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCategoryDTO updateCategoryDTO
    ) {

        CategoryResponseDTO categoryUpdated = categoryService.updateCategory(id, updateCategoryDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Category updated successfully",
                categoryUpdated
        );
    }

    @DeleteMapping("{id}")
    @Operation(summary = "Delete category", description = "Delete category. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<Boolean>> deleteCategoryById(@PathVariable UUID id) {

        categoryService.deleteCategory(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Successfully delete category",
                null
        );
    }
}
