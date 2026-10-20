package com.nexo_chain.modules.products.service;

import com.nexo_chain.modules.products.dto.*;
import com.nexo_chain.modules.products.entity.ProductEntity;
import com.nexo_chain.shared.response.PageResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface ProductService {
    ProductResponseDTO createProduct(CreateProductDTO createProductDTO);
    ProductResponseDTO updateProduct(UUID id, UpdateProductDTO updateProductDTO);
    PageResponse<ProductResponseDTO> findAllProducts(int page, int size);
    PageResponse<ProductResponseDTO> searchProducts(ProductSearchParams params);
    ProductResponseDTO findProductById(UUID id);
    void deleteProduct(UUID id);
    ProductEntity findProductEntityById(UUID id);

    ProductResponseDTO uploadProductImage(UUID id, MultipartFile file);
    ProductResponseDTO deleteProductImage(UUID id);
    Resource loadProductImage(UUID id);
}
