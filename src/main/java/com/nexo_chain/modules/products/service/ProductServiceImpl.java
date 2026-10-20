package com.nexo_chain.modules.products.service;

import com.nexo_chain.modules.categories.entity.CategoryEntity;
import com.nexo_chain.modules.categories.repository.CategoryRepository;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.enums.CompanyStatus;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.products.dto.*;
import com.nexo_chain.modules.products.entity.ProductEntity;
import com.nexo_chain.modules.products.repository.ProductRepository;
import com.nexo_chain.modules.products.repository.specifications.ProductSpecificationQuery;
import com.nexo_chain.modules.products.repository.specifications.ProductSpecifications;
import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import com.nexo_chain.shared.files.ImageFolder;
import com.nexo_chain.shared.files.ImageStorageService;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.security.CurrentUserService;
import lombok.AllArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@AllArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CompanyRepository companyRepository;
    private final CategoryRepository categoryRepository;
    private final CurrentUserService currentUserService;
    private final ImageStorageService imageStorageService;

    @Override
    public ProductResponseDTO createProduct(CreateProductDTO createProductDTO) {

        currentUserService.assertCompanyAccess(createProductDTO.companyId());

        CompanyEntity company = findActiveCompanyOrThrow(createProductDTO.companyId());
        CategoryEntity category = resolveCategory(createProductDTO.categoryId(), company.getId());

        verifySkuUniqueness(createProductDTO.companyId(), createProductDTO.sku(), null);

        ProductEntity newProduct = new ProductEntity();
        newProduct.setCompany(company);
        newProduct.setSku(createProductDTO.sku());
        newProduct.setName(createProductDTO.name());
        newProduct.setDescription(createProductDTO.description());
        newProduct.setCategory(category);
        newProduct.setUnitOfMeasure(createProductDTO.unitOfMeasure());
        newProduct.setActive(createProductDTO.active());

        ProductEntity productSaved = this.productRepository.save(newProduct);
        return ProductResponseDTO.fromEntity(productSaved);
    }

    @Override
    public ProductResponseDTO updateProduct(UUID id, UpdateProductDTO updateProductDTO) {

        ProductEntity findProduct = this.findProductEntityById(id);
        assertProductAccess(findProduct);

        UUID finalCompanyId = updateProductDTO.companyId() != null ? updateProductDTO.companyId() : findProduct.getCompany().getId();

        if (updateProductDTO.companyId() != null && !updateProductDTO.companyId().equals(findProduct.getCompany().getId())) {

            currentUserService.assertCompanyAccess(updateProductDTO.companyId());

            CompanyEntity company = findActiveCompanyOrThrow(updateProductDTO.companyId());

            if (findProduct.getCategory() != null
                    && !findProduct.getCategory().getCompany().getId().equals(company.getId())) {
                throw new ApplicationException(
                        ErrorMessage.CATEGORY_DIFFERENT_COMPANY,
                        findProduct.getCategory().getId()
                );
            }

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

        if (updateProductDTO.categoryId() != null) {
            findProduct.setCategory(resolveCategory(updateProductDTO.categoryId(), finalCompanyId));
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
        Page<ProductEntity> result = productRepository.findAll(allowedProductsSpecification(), pageable);

        return toPageResponse(result);
    }

    @Override
    public PageResponse<ProductResponseDTO> searchProducts(ProductSearchParams params) {

        ProductSpecificationQuery query = buildProductSearchQuery(params);
        Page<ProductEntity> result = productRepository.findAll(query.specification(), query.pageable());

        return toPageResponse(result);
    }

    @Override
    public ProductResponseDTO findProductById(UUID id) {

        ProductEntity findProduct = this.findProductEntityById(id);
        assertProductAccess(findProduct);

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
        assertProductAccess(product);

        if (product.getImageFileName() != null) {
            imageStorageService.deleteImage(product.getImageFileName(), ImageFolder.PRODUCTS);
        }

        productRepository.deleteById(product.getId());
    }

    @Override
    public ProductResponseDTO uploadProductImage(UUID id, MultipartFile file) {

        ProductEntity product = this.findProductEntityById(id);
        assertProductAccess(product);

        String oldFileName = product.getImageFileName();
        String newFileName = imageStorageService.storeImage(file, ImageFolder.PRODUCTS);

        product.setImageFileName(newFileName);
        ProductEntity saved = productRepository.save(product);

        if (oldFileName != null) {
            imageStorageService.deleteImage(oldFileName, ImageFolder.PRODUCTS);
        }

        return ProductResponseDTO.fromEntity(saved);
    }

    @Override
    public ProductResponseDTO deleteProductImage(UUID id) {

        ProductEntity product = this.findProductEntityById(id);
        assertProductAccess(product);

        if (product.getImageFileName() == null) {
            throw new ApplicationException(ErrorMessage.IMAGE_NOT_FOUND, id);
        }

        imageStorageService.deleteImage(product.getImageFileName(), ImageFolder.PRODUCTS);
        product.setImageFileName(null);

        return ProductResponseDTO.fromEntity(productRepository.save(product));
    }

    @Override
    public Resource loadProductImage(UUID id) {

        ProductEntity product = this.findProductEntityById(id);

        if (product.getImageFileName() == null) {
            throw new ApplicationException(ErrorMessage.IMAGE_NOT_FOUND, id);
        }

        return imageStorageService.loadImage(product.getImageFileName(), ImageFolder.PRODUCTS);
    }

    private Specification<ProductEntity> allowedProductsSpecification() {

        Specification<ProductEntity> spec = (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(ProductSpecifications.belongsToCompany(companyFilter));
        }

        return spec;
    }

    private ProductSpecificationQuery buildProductSearchQuery(ProductSearchParams params) {

        Specification<ProductEntity> spec = Specification
                .where(ProductSpecifications.isActive())
                .and(ProductSpecifications.hasSearchTerm(params.searchTerm()))
                .and(ProductSpecifications.belongsToCategory(params.categoryId()));

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(ProductSpecifications.belongsToCompany(companyFilter));
        }

        Sort sort = Sort.by(
                params.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC,
                "name"
        );

        Pageable pageable = PageRequest.of(params.page(), params.size(), sort);

        return new ProductSpecificationQuery(spec, pageable);
    }

    private PageResponse<ProductResponseDTO> toPageResponse(Page<ProductEntity> result) {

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

    private void assertProductAccess(ProductEntity product) {
        currentUserService.assertCompanyAccess(product.getCompany().getId());
    }

    private CompanyEntity findActiveCompanyOrThrow(UUID companyId) {

        CompanyEntity company = this.companyRepository.findById(companyId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.COMPANY_NOT_FOUND_ID, companyId));

        if (!CompanyStatus.ACTIVE.equals(company.getStatus())) {
            throw new ApplicationException(ErrorMessage.COMPANY_INACTIVE, companyId);
        }

        return company;
    }

    private CategoryEntity resolveCategory(UUID categoryId, UUID companyId) {

        if (categoryId == null) {
            return null;
        }

        CategoryEntity category = this.categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.CATEGORY_NOT_FOUND_ID, categoryId));

        if (!category.getCompany().getId().equals(companyId)) {
            throw new ApplicationException(ErrorMessage.CATEGORY_DIFFERENT_COMPANY, categoryId);
        }

        if (!Boolean.TRUE.equals(category.getActive())) {
            throw new ApplicationException(ErrorMessage.CATEGORY_INACTIVE, categoryId);
        }

        return category;
    }

    private void verifySkuUniqueness(UUID companyId, String sku, UUID currentId) {
        productRepository.findByCompanyIdAndSku(companyId, sku)
                .filter(p -> !p.getId().equals(currentId))
                .ifPresent(p -> {
                    throw new ApplicationException(ErrorMessage.PRODUCT_SKU_CONFLICT, sku);
                });
    }
}
