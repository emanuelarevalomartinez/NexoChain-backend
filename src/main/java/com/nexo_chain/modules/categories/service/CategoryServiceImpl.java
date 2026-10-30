package com.nexo_chain.modules.categories.service;

import com.nexo_chain.modules.categories.dto.*;
import com.nexo_chain.modules.categories.entity.CategoryEntity;
import com.nexo_chain.modules.categories.repository.CategoryRepository;
import com.nexo_chain.modules.categories.repository.specifications.CategorySpecifications;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.enums.CompanyStatus;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.products.dto.ProductResponseDTO;
import com.nexo_chain.modules.products.entity.ProductEntity;
import com.nexo_chain.modules.products.repository.ProductRepository;
import com.nexo_chain.modules.products.repository.specifications.ProductSpecifications;
import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import com.nexo_chain.modules.audit_logs.service.AuditLogService;
import com.nexo_chain.shared.files.ImageFolder;
import com.nexo_chain.shared.files.ImageStorageService;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.security.CurrentUserService;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@AllArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CompanyRepository companyRepository;
    private final ProductRepository productRepository;
    private final CurrentUserService currentUserService;
    private final AuditLogService auditLogService;
    private final ImageStorageService imageStorageService;

    @Override
    @Transactional
    public CategoryResponseDTO createCategory(CreateCategoryDTO createCategoryDTO) {

        currentUserService.assertCompanyAccess(createCategoryDTO.companyId());

        CompanyEntity company = findActiveCompanyOrThrow(createCategoryDTO.companyId());

        verifyNameUniqueness(createCategoryDTO.companyId(), createCategoryDTO.name(), null);

        CategoryEntity newCategory = new CategoryEntity();
        newCategory.setCompany(company);
        newCategory.setName(createCategoryDTO.name());
        newCategory.setDescription(createCategoryDTO.description());
        newCategory.setActive(createCategoryDTO.active());

        CategoryEntity categorySaved = this.categoryRepository.save(newCategory);

        auditLogService.record(
                "CATEGORY_CREATED",
                "CATEGORY",
                categorySaved.getId(),
                categorySaved.getCompany().getId(),
                currentUserService.getCurrentUserId(),
                Map.of(
                        "name", categorySaved.getName(),
                        "active", categorySaved.getActive()
                )
        );

        return CategoryResponseDTO.fromEntity(categorySaved);
    }

    @Override
    @Transactional
    public CategoryResponseDTO updateCategory(UUID id, UpdateCategoryDTO updateCategoryDTO) {

        CategoryEntity findCategory = this.findCategoryEntityById(id);
        currentUserService.assertCompanyAccess(findCategory.getCompany().getId());

        UUID previousCompanyId = findCategory.getCompany().getId();
        String previousName = findCategory.getName();
        String previousDescription = findCategory.getDescription();
        Boolean previousActive = findCategory.getActive();

        UUID finalCompanyId = updateCategoryDTO.companyId() != null ? updateCategoryDTO.companyId() : findCategory.getCompany().getId();

        if (updateCategoryDTO.companyId() != null && !updateCategoryDTO.companyId().equals(findCategory.getCompany().getId())) {

            currentUserService.assertCompanyAccess(updateCategoryDTO.companyId());

            if (productRepository.existsByCategoryId(id)) {
                throw new ApplicationException(ErrorMessage.CATEGORY_IN_USE, id);
            }

            CompanyEntity company = findActiveCompanyOrThrow(updateCategoryDTO.companyId());
            findCategory.setCompany(company);
        }

        if (updateCategoryDTO.name() != null && !updateCategoryDTO.name().equals(findCategory.getName())) {
            verifyNameUniqueness(finalCompanyId, updateCategoryDTO.name(), id);
            findCategory.setName(updateCategoryDTO.name());
        }

        if (updateCategoryDTO.description() != null) {
            findCategory.setDescription(updateCategoryDTO.description());
        }

        if (updateCategoryDTO.active() != null) {
            findCategory.setActive(updateCategoryDTO.active());
        }

        CategoryEntity categoryUpdated = this.categoryRepository.save(findCategory);

        auditLogService.record(
                "CATEGORY_UPDATED",
                "CATEGORY",
                categoryUpdated.getId(),
                categoryUpdated.getCompany().getId(),
                currentUserService.getCurrentUserId(),
                Map.of(
                        "previousCompanyId", previousCompanyId,
                        "companyId", categoryUpdated.getCompany().getId(),
                        "previousName", previousName,
                        "name", categoryUpdated.getName(),
                        "previousDescription", previousDescription != null ? previousDescription : "",
                        "description", categoryUpdated.getDescription() != null ? categoryUpdated.getDescription() : "",
                        "previousActive", previousActive,
                        "active", categoryUpdated.getActive()
                )
        );

        return CategoryResponseDTO.fromEntity(categoryUpdated);
    }

    @Override
    public PageResponse<CategoryResponseDTO> findAllCategories(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<CategoryEntity> result = categoryRepository.findAll(allowedCategoriesSpecification(), pageable);

        return toPageResponse(result);
    }

    @Override
    public PageResponse<CategoryResponseDTO> searchCategories(CategorySearchParams params) {

        Specification<CategoryEntity> spec = Specification
                .where(CategorySpecifications.isActive())
                .and(CategorySpecifications.hasName(params.searchTerm()));

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(CategorySpecifications.belongsToCompany(companyFilter));
        }

        Sort sort = Sort.by(
                params.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC,
                "name"
        );

        Pageable pageable = PageRequest.of(params.page(), params.size(), sort);
        Page<CategoryEntity> result = categoryRepository.findAll(spec, pageable);

        return toPageResponse(result);
    }

    @Override
    public PageResponse<ProductResponseDTO> findProductsByCategory(
            UUID categoryId,
            int page,
            int size,
            boolean ascending,
            String searchTerm,
            Boolean active
    ) {

        CategoryEntity category = findCategoryEntityById(categoryId);
        currentUserService.assertCompanyAccess(category.getCompany().getId());

        Specification<ProductEntity> spec = Specification
                .where(ProductSpecifications.belongsToCategory(categoryId))
                .and(ProductSpecifications.belongsToCompany(category.getCompany().getId()))
                .and(ProductSpecifications.hasSearchTerm(searchTerm))
                .and(ProductSpecifications.hasActive(active));

        Sort sort = Sort.by(
                ascending ? Sort.Direction.ASC : Sort.Direction.DESC,
                "name"
        );

        Page<ProductEntity> result = productRepository.findAll(
                spec,
                PageRequest.of(page, size, sort)
        );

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
    public CategoryResponseDTO findCategoryById(UUID id) {

        CategoryEntity findCategory = this.findCategoryEntityById(id);
        currentUserService.assertCompanyAccess(findCategory.getCompany().getId());

        return CategoryResponseDTO.fromEntity(findCategory);
    }

    @Override
    public CategoryEntity findCategoryEntityById(UUID id) {

        return this.categoryRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.CATEGORY_NOT_FOUND_ID, id));
    }

    @Override
    @Transactional
    public void deleteCategory(UUID id) {

        CategoryEntity category = this.findCategoryEntityById(id);
        currentUserService.assertCompanyAccess(category.getCompany().getId());

        if (productRepository.existsByCategoryId(id)) {
            throw new ApplicationException(ErrorMessage.CATEGORY_IN_USE, id);
        }

        UUID companyId = category.getCompany().getId();
        String name = category.getName();

        categoryRepository.deleteById(category.getId());

        auditLogService.record(
                "CATEGORY_DELETED",
                "CATEGORY",
                id,
                companyId,
                currentUserService.getCurrentUserId(),
                Map.of("name", name)
        );
    }

    @Override
    @Transactional
    public CategoryResponseDTO uploadCategoryImage(UUID id, MultipartFile file) {

        CategoryEntity category = findCategoryEntityById(id);
        currentUserService.assertCompanyAccess(category.getCompany().getId());

        String oldFileName = category.getImageFileName();
        String newFileName = imageStorageService.storeImage(file, ImageFolder.CATEGORIES);

        category.setImageFileName(newFileName);
        CategoryEntity saved = categoryRepository.save(category);

        if (oldFileName != null) {
            imageStorageService.deleteImage(oldFileName, ImageFolder.CATEGORIES);
        }

        auditLogService.record(
                "CATEGORY_IMAGE_UPLOADED",
                "CATEGORY",
                saved.getId(),
                saved.getCompany().getId(),
                currentUserService.getCurrentUserId(),
                Map.of("imageFileName", newFileName)
        );

        return CategoryResponseDTO.fromEntity(saved);
    }

    @Override
    @Transactional
    public CategoryResponseDTO deleteCategoryImage(UUID id) {

        CategoryEntity category = findCategoryEntityById(id);
        currentUserService.assertCompanyAccess(category.getCompany().getId());

        if (category.getImageFileName() == null) {
            throw new ApplicationException(ErrorMessage.IMAGE_NOT_FOUND, id);
        }

        String oldFileName = category.getImageFileName();
        imageStorageService.deleteImage(oldFileName, ImageFolder.CATEGORIES);
        category.setImageFileName(null);

        CategoryEntity saved = categoryRepository.save(category);

        auditLogService.record(
                "CATEGORY_IMAGE_DELETED",
                "CATEGORY",
                saved.getId(),
                saved.getCompany().getId(),
                currentUserService.getCurrentUserId(),
                Map.of("imageFileName", oldFileName)
        );

        return CategoryResponseDTO.fromEntity(saved);
    }

    @Override
    public Resource loadCategoryImage(UUID id) {

        CategoryEntity category = findCategoryEntityById(id);

        if (category.getImageFileName() == null) {
            throw new ApplicationException(ErrorMessage.IMAGE_NOT_FOUND, id);
        }

        return imageStorageService.loadImage(category.getImageFileName(), ImageFolder.CATEGORIES);
    }

    private Specification<CategoryEntity> allowedCategoriesSpecification() {

        Specification<CategoryEntity> spec = (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(CategorySpecifications.belongsToCompany(companyFilter));
        }

        return spec;
    }

    private PageResponse<CategoryResponseDTO> toPageResponse(Page<CategoryEntity> result) {

        return new PageResponse<>(
                result.getContent()
                        .stream()
                        .map(CategoryResponseDTO::fromEntity)
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    private CompanyEntity findActiveCompanyOrThrow(UUID companyId) {

        CompanyEntity company = this.companyRepository.findById(companyId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.COMPANY_NOT_FOUND_ID, companyId));

        if (!CompanyStatus.ACTIVE.equals(company.getStatus())) {
            throw new ApplicationException(ErrorMessage.COMPANY_INACTIVE, companyId);
        }

        return company;
    }

    private void verifyNameUniqueness(UUID companyId, String name, UUID currentId) {
        categoryRepository.findByCompanyIdAndName(companyId, name)
                .filter(c -> !c.getId().equals(currentId))
                .ifPresent(c -> {
                    throw new ApplicationException(ErrorMessage.CATEGORY_NAME_CONFLICT, name);
                });
    }
}
