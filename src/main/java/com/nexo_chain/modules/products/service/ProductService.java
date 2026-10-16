package com.nexo_chain.modules.products.service;

import com.nexo_chain.modules.products.dto.*;
import com.nexo_chain.modules.products.entity.ProductEntity;
import com.nexo_chain.shared.response.PageResponse;

import java.util.UUID;

public interface ProductService {
    ProductResponseDTO createProduct(CreateProductDTO createProductDTO);
    ProductResponseDTO updateProduct(UUID id, UpdateProductDTO updateProductDTO);
    PageResponse<ProductResponseDTO> findAllProducts(int page, int size);
    ProductResponseDTO findProductById(UUID id);
    void deleteProduct(UUID id);
    ProductEntity findProductEntityById(UUID id);
}