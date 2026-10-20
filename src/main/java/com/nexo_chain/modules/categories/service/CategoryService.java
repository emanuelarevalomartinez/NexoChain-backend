package com.nexo_chain.modules.categories.service;

import com.nexo_chain.modules.categories.dto.*;
import com.nexo_chain.modules.categories.entity.CategoryEntity;
import com.nexo_chain.shared.response.PageResponse;

import java.util.UUID;

public interface CategoryService {
    CategoryResponseDTO createCategory(CreateCategoryDTO createCategoryDTO);
    CategoryResponseDTO updateCategory(UUID id, UpdateCategoryDTO updateCategoryDTO);
    PageResponse<CategoryResponseDTO> findAllCategories(int page, int size);
    PageResponse<CategoryResponseDTO> searchCategories(CategorySearchParams params);
    CategoryResponseDTO findCategoryById(UUID id);
    CategoryEntity findCategoryEntityById(UUID id);
    void deleteCategory(UUID id);
}
