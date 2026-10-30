package com.nexo_chain.modules.categories.service;

import com.nexo_chain.modules.categories.dto.*;
import com.nexo_chain.modules.categories.entity.CategoryEntity;
import com.nexo_chain.modules.products.dto.ProductResponseDTO;
import com.nexo_chain.shared.response.PageResponse;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface CategoryService {
    CategoryResponseDTO createCategory(CreateCategoryDTO createCategoryDTO);
    CategoryResponseDTO updateCategory(UUID id, UpdateCategoryDTO updateCategoryDTO);
    PageResponse<CategoryResponseDTO> findAllCategories(int page, int size);
    PageResponse<CategoryResponseDTO> searchCategories(CategorySearchParams params);
    PageResponse<ProductResponseDTO> findProductsByCategory(
            UUID categoryId,
            int page,
            int size,
            boolean ascending,
            String searchTerm,
            Boolean active
    );
    CategoryResponseDTO findCategoryById(UUID id);
    CategoryEntity findCategoryEntityById(UUID id);

    CategoryResponseDTO uploadCategoryImage(UUID id, MultipartFile file);
    CategoryResponseDTO deleteCategoryImage(UUID id);
    Resource loadCategoryImage(UUID id);

    void deleteCategory(UUID id);
}
