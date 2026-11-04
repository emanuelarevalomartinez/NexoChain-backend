package com.nexo_chain.modules.product_components.service;

import com.nexo_chain.modules.audit_logs.service.AuditLogService;
import com.nexo_chain.modules.companies.enums.CompanyStatus;
import com.nexo_chain.modules.product_components.dto.*;
import com.nexo_chain.modules.product_components.entity.ProductComponentEntity;
import com.nexo_chain.modules.product_components.repository.ProductComponentRepository;
import com.nexo_chain.modules.product_components.repository.specifications.ProductComponentSpecifications;
import com.nexo_chain.modules.products.entity.ProductEntity;
import com.nexo_chain.modules.products.repository.ProductRepository;
import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.security.CurrentUserService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@AllArgsConstructor
public class ProductComponentServiceImpl implements ProductComponentService {

    private final ProductComponentRepository productComponentRepository;
    private final ProductRepository productRepository;
    private final CurrentUserService currentUserService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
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

        auditLogService.record(
                "PRODUCT_COMPONENT_CREATED",
                "PRODUCT_COMPONENT",
                saved.getId(),
                product.getCompany().getId(),
                currentUserService.getCurrentUserId(),
                Map.of(
                        "productId", product.getId(),
                        "componentProductId", componentProduct.getId(),
                        "quantity", saved.getQuantity()
                )
        );

        return ProductComponentResponseDTO.fromEntity(saved);
    }

    @Override
    @Transactional
    public List<ProductComponentResponseDTO> createProductComponents(ProductComponentsBulkDTO productComponentsBulkDTO) {

        ProductEntity product = findProductOrThrow(productComponentsBulkDTO.productId());
        List<ProductComponentItemDTO> items = productComponentsBulkDTO.components();

        if (items == null || items.isEmpty()) {
            throw new ApplicationException(
                    ErrorMessage.PRODUCT_COMPONENTS_REQUIRED,
                    product.getId()
            );
        }

        Set<UUID> requestedComponentIds = new HashSet<>();
        List<ProductComponentEntity> newComponents = new ArrayList<>();

        for (ProductComponentItemDTO item : items) {
            if (!requestedComponentIds.add(item.componentProductId())) {
                throw new ApplicationException(
                        ErrorMessage.PRODUCT_COMPONENT_DUPLICATED,
                        item.componentProductId()
                );
            }

            ProductEntity componentProduct = findProductOrThrow(item.componentProductId());
            verifyValidRelation(product, componentProduct);
            verifyComponentUniqueness(product.getId(), componentProduct.getId(), null);

            ProductComponentEntity newComponent = new ProductComponentEntity();
            newComponent.setProduct(product);
            newComponent.setComponentProduct(componentProduct);
            newComponent.setQuantity(item.quantity());
            newComponents.add(newComponent);
        }

        List<ProductComponentEntity> saved = productComponentRepository.saveAll(newComponents);

        auditLogService.record(
                "PRODUCT_COMPONENTS_BULK_CREATED",
                "PRODUCT",
                product.getId(),
                product.getCompany().getId(),
                currentUserService.getCurrentUserId(),
                Map.of(
                        "createdComponents", saved.size(),
                        "componentIds", saved.stream()
                                .map(component -> component.getComponentProduct().getId())
                                .toList()
                )
        );

        return saved.stream()
                .map(ProductComponentResponseDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public ProductComponentResponseDTO updateProductComponent(UUID id, UpdateProductComponentDTO updateProductComponentDTO) {

        ProductComponentEntity findComponent = this.findProductComponentEntityById(id);
        assertComponentAccess(findComponent);

        UUID previousComponentProductId = findComponent.getComponentProduct().getId();
        java.math.BigDecimal previousQuantity = findComponent.getQuantity();

        if (updateProductComponentDTO.componentProductId() != null && !updateProductComponentDTO.componentProductId().equals(findComponent.getComponentProduct().getId())) {

            ProductEntity newComponentProduct = findProductOrThrow(updateProductComponentDTO.componentProductId());
            verifyValidRelation(findComponent.getProduct(), newComponentProduct);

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

        auditLogService.record(
                "PRODUCT_COMPONENT_UPDATED",
                "PRODUCT_COMPONENT",
                updated.getId(),
                updated.getProduct().getCompany().getId(),
                currentUserService.getCurrentUserId(),
                Map.of(
                        "productId", updated.getProduct().getId(),
                        "previousComponentProductId", previousComponentProductId,
                        "componentProductId", updated.getComponentProduct().getId(),
                        "previousQuantity", previousQuantity,
                        "quantity", updated.getQuantity()
                )
        );

        return ProductComponentResponseDTO.fromEntity(updated);
    }

    @Override
    @Transactional
    public List<ProductComponentResponseDTO> replaceProductComponents(ProductComponentsBulkDTO productComponentsBulkDTO) {

        ProductEntity product = findProductOrThrow(productComponentsBulkDTO.productId());
        List<ProductComponentItemDTO> items = productComponentsBulkDTO.components() != null
                ? productComponentsBulkDTO.components()
                : List.of();

        Set<UUID> requestedComponentIds = new HashSet<>();
        List<ProductComponentEntity> newComponents = new ArrayList<>();

        for (ProductComponentItemDTO item : items) {
            if (!requestedComponentIds.add(item.componentProductId())) {
                throw new ApplicationException(
                        ErrorMessage.PRODUCT_COMPONENT_DUPLICATED,
                        item.componentProductId()
                );
            }

            ProductEntity componentProduct = findProductOrThrow(item.componentProductId());
            verifyValidRelation(product, componentProduct);

            ProductComponentEntity newComponent = new ProductComponentEntity();
            newComponent.setProduct(product);
            newComponent.setComponentProduct(componentProduct);
            newComponent.setQuantity(item.quantity());
            newComponents.add(newComponent);
        }

        List<UUID> previousComponentIds = productComponentRepository
                .findAllByProductIdOrderByCreatedAtAsc(product.getId())
                .stream()
                .map(component -> component.getComponentProduct().getId())
                .toList();

        productComponentRepository.deleteAllByProductId(product.getId());
        productComponentRepository.flush();

        List<ProductComponentEntity> saved = productComponentRepository.saveAll(newComponents);

        auditLogService.record(
                "PRODUCT_COMPONENTS_REPLACED",
                "PRODUCT",
                product.getId(),
                product.getCompany().getId(),
                currentUserService.getCurrentUserId(),
                Map.of(
                        "previousComponentIds", previousComponentIds,
                        "componentIds", saved.stream()
                                .map(component -> component.getComponentProduct().getId())
                                .toList(),
                        "totalComponents", saved.size()
                )
        );

        return saved.stream()
                .map(ProductComponentResponseDTO::fromEntity)
                .toList();
    }

    @Override
    public List<ProductComponentResponseDTO> findProductComponentsByProduct(UUID productId) {

        ProductEntity product = findProductOrThrow(productId);
        currentUserService.assertCompanyAccess(product.getCompany().getId());

        return productComponentRepository.findAllByProductIdOrderByCreatedAtAsc(productId)
                .stream()
                .map(ProductComponentResponseDTO::fromEntity)
                .toList();
    }

    @Override
    public PageResponse<ProductComponentResponseDTO> findAllProductComponents(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<ProductComponentEntity> result = productComponentRepository.findAll(
                allowedComponentsSpecification(),
                pageable
        );

        return toPageResponse(result);
    }

    @Override
    public PageResponse<ProductComponentResponseDTO> searchProductComponents(ProductComponentSearchParams params) {

        Specification<ProductComponentEntity> spec = Specification
                .where(ProductComponentSpecifications.hasSearchTerm(params.searchTerm()))
                .and(ProductComponentSpecifications.belongsToProduct(params.productId()))
                .and(ProductComponentSpecifications.hasProductActive(params.active()));

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(ProductComponentSpecifications.belongsToCompany(companyFilter));
        }

        Sort sort = Sort.by(
                params.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC,
                "createdAt"
        );

        Pageable pageable = PageRequest.of(params.page(), params.size(), sort);
        Page<ProductComponentEntity> result = productComponentRepository.findAll(spec, pageable);

        return toPageResponse(result);
    }

    @Override
    public ProductComponentResponseDTO findProductComponentById(UUID id) {

        ProductComponentEntity findComponent = this.findProductComponentEntityById(id);
        assertComponentAccess(findComponent);

        return ProductComponentResponseDTO.fromEntity(findComponent);
    }

    @Override
    public ProductComponentEntity findProductComponentEntityById(UUID id) {

        return this.productComponentRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(
                        ErrorMessage.PRODUCT_COMPONENT_NOT_FOUND_ID, id));
    }

    @Override
    @Transactional
    public void deleteProductComponent(UUID id) {

        ProductComponentEntity component = this.findProductComponentEntityById(id);
        assertComponentAccess(component);

        UUID companyId = component.getProduct().getCompany().getId();
        UUID productId = component.getProduct().getId();
        UUID componentProductId = component.getComponentProduct().getId();
        java.math.BigDecimal quantity = component.getQuantity();

        productComponentRepository.deleteById(component.getId());

        auditLogService.record(
                "PRODUCT_COMPONENT_DELETED",
                "PRODUCT_COMPONENT",
                id,
                companyId,
                currentUserService.getCurrentUserId(),
                Map.of(
                        "productId", productId,
                        "componentProductId", componentProductId,
                        "quantity", quantity
                )
        );
    }

    private Specification<ProductComponentEntity> allowedComponentsSpecification() {

        Specification<ProductComponentEntity> spec =
                (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(ProductComponentSpecifications.belongsToCompany(companyFilter));
        }

        return spec;
    }

    private PageResponse<ProductComponentResponseDTO> toPageResponse(Page<ProductComponentEntity> result) {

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

    private void assertComponentAccess(ProductComponentEntity component) {
        currentUserService.assertCompanyAccess(component.getProduct().getCompany().getId());
    }

    private ProductEntity findProductOrThrow(UUID productId) {

        ProductEntity product = this.productRepository.findById(productId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.PRODUCT_NOT_FOUND_ID, productId));

        currentUserService.assertCompanyAccess(product.getCompany().getId());

        if (!CompanyStatus.ACTIVE.equals(product.getCompany().getStatus())) {
            throw new ApplicationException(ErrorMessage.COMPANY_INACTIVE, product.getCompany().getId());
        }

        return product;
    }

    private void verifyValidRelation(ProductEntity product, ProductEntity componentProduct) {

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
