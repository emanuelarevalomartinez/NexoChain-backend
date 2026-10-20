package com.nexo_chain.modules.product_components.service;

import com.nexo_chain.modules.product_components.dto.*;
import com.nexo_chain.modules.product_components.entity.ProductComponentEntity;
import com.nexo_chain.shared.response.PageResponse;

import java.util.UUID;

public interface ProductComponentService {
    ProductComponentResponseDTO createProductComponent(CreateProductComponentDTO createProductComponentDTO);
    ProductComponentResponseDTO updateProductComponent(UUID id, UpdateProductComponentDTO updateProductComponentDTO);
    PageResponse<ProductComponentResponseDTO> findAllProductComponents(int page, int size);
    PageResponse<ProductComponentResponseDTO> searchProductComponents(ProductComponentSearchParams params);
    ProductComponentResponseDTO findProductComponentById(UUID id);
    void deleteProductComponent(UUID id);
    ProductComponentEntity findProductComponentEntityById(UUID id);
}
