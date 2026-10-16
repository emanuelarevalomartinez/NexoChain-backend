package com.nexo_chain.modules.products.service;

import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.enums.CompanyStatus;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.products.dto.*;
import com.nexo_chain.modules.products.entity.ProductEntity;
import com.nexo_chain.modules.products.repository.ProductRepository;
import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import com.nexo_chain.shared.response.PageResponse;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CompanyRepository companyRepository;

    @Override
    public ProductResponseDTO createProduct(CreateProductDTO createProductDTO) {

        CompanyEntity company = findActiveCompanyOrThrow(createProductDTO.companyId());

        verifySkuUniqueness(createProductDTO.companyId(), createProductDTO.sku(), null);

        ProductEntity newProduct = new ProductEntity();
        newProduct.setCompany(company);
        newProduct.setSku(createProductDTO.sku());
        newProduct.setName(createProductDTO.name());
        newProduct.setDescription(createProductDTO.description());
        newProduct.setCategory(createProductDTO.category());
        newProduct.setUnitOfMeasure(createProductDTO.unitOfMeasure());
        newProduct.setActive(createProductDTO.active());

        ProductEntity productSaved = this.productRepository.save(newProduct);
        return ProductResponseDTO.fromEntity(productSaved);
    }

    @Override
    public ProductResponseDTO updateProduct(UUID id, UpdateProductDTO updateProductDTO) {

        ProductEntity findProduct = this.findProductEntityById(id);

        UUID finalCompanyId = updateProductDTO.companyId() != null ? updateProductDTO.companyId() : findProduct.getCompany().getId();

        if (updateProductDTO.companyId() != null && !updateProductDTO.companyId().equals(findProduct.getCompany().getId())) {
            CompanyEntity company = findActiveCompanyOrThrow(updateProductDTO.companyId());
            findProduct.setCompany(company);
        }

        if (updateProductDTO.sku() != null && !updateProductDTO.sku().equals(findProduct.getSku())) {
            verifySkuUniqueness(finalCompanyId, updateProductDTO.sku(), id);
            findProduct.setSku(updateProductDTO.sku());
        }

        if (updateProductDTO.name() != null) {
            findProduct.setName(updateProductDTO.name());
        }

        if (updateProductDTO.description() != null) {
            findProduct.setDescription(updateProductDTO.description());
        }

        if (updateProductDTO.category() != null) {
            findProduct.setCategory(updateProductDTO.category());
        }

        if (updateProductDTO.unitOfMeasure() != null) {
            findProduct.setUnitOfMeasure(updateProductDTO.unitOfMeasure());
        }

        if (updateProductDTO.active() != null) {
            findProduct.setActive(updateProductDTO.active());
        }

        ProductEntity productUpdated = this.productRepository.save(findProduct);
        return ProductResponseDTO.fromEntity(productUpdated);
    }

    @Override
    public PageResponse<ProductResponseDTO> findAllProducts(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<ProductEntity> result = productRepository.findAllProductsPaged(pageable);

        return new PageResponse<>(
                result.getContent()
                        .stream()
                        .map(ProductResponseDTO::fromEntity)
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Override
    public ProductResponseDTO findProductById(UUID id) {

        ProductEntity findProduct = this.findProductEntityById(id);
        return ProductResponseDTO.fromEntity(findProduct);
    }

    @Override
    public ProductEntity findProductEntityById(UUID id) {

        return this.productRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.PRODUCT_NOT_FOUND_ID, id));
    }

    @Override
    public void deleteProduct(UUID id) {
        ProductEntity product = this.findProductEntityById(id);
        productRepository.deleteById(product.getId());
    }

    private CompanyEntity findActiveCompanyOrThrow(UUID companyId) {

        CompanyEntity company = this.companyRepository.findById(companyId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.COMPANY_NOT_FOUND_ID, companyId));

        if (!CompanyStatus.ACTIVE.equals(company.getStatus())) {
            throw new ApplicationException(ErrorMessage.COMPANY_INACTIVE, companyId);
        }

        return company;
    }

    private void verifySkuUniqueness(UUID companyId, String sku, UUID currentId) {
        productRepository.findByCompanyIdAndSku(companyId, sku)
                .filter(p -> !p.getId().equals(currentId))
                .ifPresent(p -> {
                    throw new ApplicationException(ErrorMessage.PRODUCT_SKU_CONFLICT, sku);
                });
    }
}