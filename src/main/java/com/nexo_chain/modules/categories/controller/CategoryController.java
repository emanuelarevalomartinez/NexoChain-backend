package com.nexo_chain.modules.categories.controller;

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
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/categories")
@AllArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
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

    @GetMapping("{id}")
    public ResponseEntity<ApiResponse<CategoryResponseDTO>> findCategoryById(@PathVariable UUID id) {

        CategoryResponseDTO category = categoryService.findCategoryById(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                category
        );
    }

    @PutMapping("{id}")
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
    public ResponseEntity<ApiResponse<Boolean>> deleteCategoryById(@PathVariable UUID id) {

        categoryService.deleteCategory(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Successfully delete category",
                null
        );
    }
}
