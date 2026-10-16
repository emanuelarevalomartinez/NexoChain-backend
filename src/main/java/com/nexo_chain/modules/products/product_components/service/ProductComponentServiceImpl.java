package com.nexo_chain.modules.products.product_components.service;


import com.nexo_chain.modules.companies.enums.CompanyStatus;
import com.nexo_chain.modules.products.dto.*;
import com.nexo_chain.modules.products.entity.ProductEntity;
import com.nexo_chain.modules.products.product_components.dto.*;
import com.nexo_chain.modules.products.product_components.entity.ProductComponentEntity;
import com.nexo_chain.modules.products.product_components.repository.ProductComponentRepository;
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
public class ProductComponentServiceImpl implements ProductComponentService {

    private final ProductComponentRepository productComponentRepository;
    private final ProductRepository productRepository;

    @Override
    public ProductComponentResponseDTO createProductComponent(CreateProductComponentDTO createProductComponentDTO) {

        ProductEntity product = findProductOrThrow(createProductComponentDTO.productId());
        ProductEntity componentProduct = findProductOrThrow(createProductComponentDTO.componentProductId());

        if (product.getId().equals(componentProduct.getId())) {
            throw new ApplicationException(
                    ErrorMessage.PRODUCT_COMPONENT_SELF_REFERENCE,
                    product.getId()
            );
        }

        if (!product.getCompany().getId().equals(componentProduct.getCompany().getId())) {
            throw new ApplicationException(
                    ErrorMessage.PRODUCT_COMPONENT_DIFFERENT_COMPANY,
                    product.getId()
            );
        }

        verifyComponentUniqueness(
                createProductComponentDTO.productId(),
                createProductComponentDTO.componentProductId(),
                null
        );

        ProductComponentEntity newComponent = new ProductComponentEntity();
        newComponent.setProduct(product);
        newComponent.setComponentProduct(componentProduct);
        newComponent.setQuantity(createProductComponentDTO.quantity());

        ProductComponentEntity saved = productComponentRepository.save(newComponent);
        return ProductComponentResponseDTO.fromEntity(saved);
    }

    @Override
    public ProductComponentResponseDTO updateProductComponent(UUID id, UpdateProductComponentDTO updateProductComponentDTO) {

        ProductComponentEntity findComponent = this.findProductComponentEntityById(id);

        if (updateProductComponentDTO.componentProductId() != null && !updateProductComponentDTO.componentProductId().equals(findComponent.getComponentProduct().getId())) {

            ProductEntity newComponentProduct = findProductOrThrow(updateProductComponentDTO.componentProductId());

            if (findComponent.getProduct().getId().equals(newComponentProduct.getId())) {
                throw new ApplicationException(
                        ErrorMessage.PRODUCT_COMPONENT_SELF_REFERENCE,
                        findComponent.getProduct().getId()
                );
            }

            if (!findComponent.getProduct().getCompany().getId().equals(newComponentProduct.getCompany().getId())) {
                throw new ApplicationException(
                        ErrorMessage.PRODUCT_COMPONENT_DIFFERENT_COMPANY,
                        findComponent.getProduct().getId()
                );
            }

            verifyComponentUniqueness(
                    findComponent.getProduct().getId(),
                    updateProductComponentDTO.componentProductId(),
                    id
            );

            findComponent.setComponentProduct(newComponentProduct);
        }

        if (updateProductComponentDTO.quantity() != null) {
            findComponent.setQuantity(updateProductComponentDTO.quantity());
        }

        ProductComponentEntity updated = productComponentRepository.save(findComponent);
        return ProductComponentResponseDTO.fromEntity(updated);
    }

    @Override
    public PageResponse<ProductComponentResponseDTO> findAllProductComponents(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<ProductComponentEntity> result = productComponentRepository.findAllProductComponentsPaged(pageable);

        return new PageResponse<>(
                result.getContent()
                        .stream()
                        .map(ProductComponentResponseDTO::fromEntity)
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Override
    public ProductComponentResponseDTO findProductComponentById(UUID id) {

        ProductComponentEntity findComponent = this.findProductComponentEntityById(id);
        return ProductComponentResponseDTO.fromEntity(findComponent);
    }

    @Override
    public ProductComponentEntity findProductComponentEntityById(UUID id) {

        return this.productComponentRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(
                        ErrorMessage.PRODUCT_COMPONENT_NOT_FOUND_ID, id));
    }

    @Override
    public void deleteProductComponent(UUID id) {
        ProductComponentEntity component = this.findProductComponentEntityById(id);
        productComponentRepository.deleteById(component.getId());
    }

    private ProductEntity findProductOrThrow(UUID productId) {

        ProductEntity product = this.productRepository.findById(productId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.PRODUCT_NOT_FOUND_ID, productId));

        if (!CompanyStatus.ACTIVE.equals(product.getCompany().getStatus())) {
            throw new ApplicationException(ErrorMessage.COMPANY_INACTIVE, product.getCompany().getId());
        }

        return product;
    }

    private void verifyComponentUniqueness(UUID productId, UUID componentProductId, UUID currentId) {

        productComponentRepository.findByProductIdAndComponentProductId(productId, componentProductId)
                .filter(pc -> !pc.getId().equals(currentId))
                .ifPresent(pc -> {
                    throw new ApplicationException(
                            ErrorMessage.PRODUCT_COMPONENT_CONFLICT,
                            componentProductId
                    );
                });
    }
}
