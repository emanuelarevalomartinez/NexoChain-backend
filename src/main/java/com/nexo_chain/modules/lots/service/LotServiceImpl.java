package com.nexo_chain.modules.lots.service;

import com.nexo_chain.modules.audit_logs.service.AuditLogService;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.inventory.service.InventoryService;
import com.nexo_chain.modules.lots.dto.*;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.enums.LotQuality;
import com.nexo_chain.modules.lots.enums.LotStatus;
import com.nexo_chain.modules.box_lots.repository.BoxLotRepository;
import com.nexo_chain.modules.lots.repository.LotRepository;
import com.nexo_chain.modules.lots.repository.specifications.LotSpecifications;
import com.nexo_chain.modules.products.entity.ProductEntity;
import com.nexo_chain.modules.products.repository.ProductRepository;
import com.nexo_chain.modules.users.entity.UserEntity;
import com.nexo_chain.modules.users.repository.UserRepository;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Service
@AllArgsConstructor
public class LotServiceImpl implements LotService {

    private final LotRepository lotRepository;
    private final BoxLotRepository boxLotRepository;
    private final ProductRepository productRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final ImageStorageService imageStorageService;
    private final InventoryService inventoryService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public LotResponseDTO createLot(CreateLotDTO createLotDTO) {

        ProductEntity product = findProductOrThrow(createLotDTO.productId());
        currentUserService.assertCompanyAccess(product.getCompany().getId());

        validateDates(createLotDTO.manufactureDate(), createLotDTO.expirationDate());

        CompanyEntity originCompany = product.getCompany();
        verifyLotCodeUniqueness(originCompany.getId(), createLotDTO.lotCode(), null);

        CompanyEntity previousCompany = createLotDTO.previousCompanyId() != null
                ? findCompanyOrThrow(createLotDTO.previousCompanyId())
                : null;

        UserEntity creator = findCurrentUserEntity();

        LotEntity newLot = new LotEntity();
        newLot.setProduct(product);
        newLot.setOriginCompany(originCompany);
        newLot.setPreviousCompany(previousCompany);
        newLot.setLotCode(createLotDTO.lotCode());
        newLot.setQrToken(UUID.randomUUID());
        newLot.setStatus(createLotDTO.status() != null ? createLotDTO.status() : LotStatus.ACTIVE);
        newLot.setQuality(createLotDTO.quality() != null ? createLotDTO.quality() : LotQuality.STANDARD);
        newLot.setInitialQuantity(createLotDTO.initialQuantity());
        newLot.setManufactureDate(createLotDTO.manufactureDate());
        newLot.setExpirationDate(createLotDTO.expirationDate());
        newLot.setCreatedBy(creator);

        LotEntity saved = lotRepository.saveAndFlush(newLot);
        inventoryService.registerLotCreated(saved, creator.getId());

        auditLogService.record(
                "LOT_CREATED",
                "LOT",
                saved.getId(),
                originCompany.getId(),
                creator.getId(),
                Map.of(
                        "lotCode", saved.getLotCode(),
                        "productId", product.getId(),
                        "initialQuantity", saved.getInitialQuantity()
                )
        );

        return LotResponseDTO.fromEntity(saved);
    }

    @Override
    public LotResponseDTO updateLot(UUID id, UpdateLotDTO updateLotDTO) {

        LotEntity findLot = this.findLotEntityById(id);
        assertLotAccess(findLot);

        if (updateLotDTO.lotCode() != null && !updateLotDTO.lotCode().equals(findLot.getLotCode())) {
            verifyLotCodeUniqueness(findLot.getOriginCompany().getId(), updateLotDTO.lotCode(), id);
            findLot.setLotCode(updateLotDTO.lotCode());
        }

        if (updateLotDTO.previousCompanyId() != null
                && (findLot.getPreviousCompany() == null
                || !updateLotDTO.previousCompanyId().equals(findLot.getPreviousCompany().getId()))) {
            findLot.setPreviousCompany(findCompanyOrThrow(updateLotDTO.previousCompanyId()));
        }

        LocalDate manufactureDate = updateLotDTO.manufactureDate() != null
                ? updateLotDTO.manufactureDate()
                : findLot.getManufactureDate();

        LocalDate expirationDate = updateLotDTO.expirationDate() != null
                ? updateLotDTO.expirationDate()
                : findLot.getExpirationDate();

        validateDates(manufactureDate, expirationDate);

        if (updateLotDTO.manufactureDate() != null) {
            findLot.setManufactureDate(updateLotDTO.manufactureDate());
        }

        if (updateLotDTO.expirationDate() != null) {
            findLot.setExpirationDate(updateLotDTO.expirationDate());
        }

        if (updateLotDTO.quality() != null) {
            findLot.setQuality(updateLotDTO.quality());
        }

        LotEntity updated = lotRepository.saveAndFlush(findLot);

        auditLogService.record(
                "LOT_UPDATED",
                "LOT",
                updated.getId(),
                updated.getOriginCompany().getId(),
                currentUserService.getCurrentUserId(),
                Map.of("lotCode", updated.getLotCode())
        );

        return LotResponseDTO.fromEntity(updated);
    }

    @Override
    public PageResponse<LotResponseDTO> findAllLots(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<LotEntity> result = lotRepository.findAll(allowedLotsSpecification(), pageable);

        return toPageResponse(result);
    }

    @Override
    public PageResponse<LotResponseDTO> searchLots(LotSearchParams params) {

        Specification<LotEntity> spec = Specification
                .where(LotSpecifications.hasSearchTerm(params.searchTerm()))
                .and(LotSpecifications.hasStatus(params.status()))
                .and(LotSpecifications.hasQuality(params.quality()))
                .and(LotSpecifications.belongsToProduct(params.productId()));

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(LotSpecifications.belongsToCompany(companyFilter));
        }

        Sort sort = Sort.by(
                params.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC,
                "createdAt"
        );

        Pageable pageable = PageRequest.of(params.page(), params.size(), sort);
        Page<LotEntity> result = lotRepository.findAll(spec, pageable);

        return toPageResponse(result);
    }

    @Override
    public LotResponseDTO findLotById(UUID id) {

        LotEntity findLot = this.findLotEntityById(id);
        assertLotAccess(findLot);

        return LotResponseDTO.fromEntity(findLot);
    }

    @Override
    public LotEntity findLotEntityById(UUID id) {

        return this.lotRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.LOT_NOT_FOUND_ID, id));
    }

    @Override
    public void deleteLot(UUID id) {

        LotEntity lot = this.findLotEntityById(id);
        assertLotAccess(lot);

        if (inventoryService.hasMovements(id)) {
            throw new ApplicationException(ErrorMessage.LOT_HAS_INVENTORY_RECORDS, id);
        }

        UUID companyId = lot.getOriginCompany().getId();
        String lotCode = lot.getLotCode();

        if (lot.getImageFileName() != null) {
            imageStorageService.deleteImage(lot.getImageFileName(), ImageFolder.LOTS);
        }

        boxLotRepository.deleteAllByLotId(id);

        try {
            lotRepository.deleteById(lot.getId());
            lotRepository.flush();
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            throw new ApplicationException(ErrorMessage.LOT_HAS_DEPENDENCIES, id);
        }

        auditLogService.record(
                "LOT_DELETED",
                "LOT",
                id,
                companyId,
                currentUserService.getCurrentUserId(),
                Map.of("lotCode", lotCode)
        );
    }

    @Override
    public LotResponseDTO uploadLotImage(UUID id, MultipartFile file) {

        LotEntity lot = this.findLotEntityById(id);
        assertLotAccess(lot);

        String oldFileName = lot.getImageFileName();
        String newFileName = imageStorageService.storeImage(file, ImageFolder.LOTS);

        lot.setImageFileName(newFileName);
        LotEntity saved = lotRepository.save(lot);

        if (oldFileName != null) {
            imageStorageService.deleteImage(oldFileName, ImageFolder.LOTS);
        }

        return LotResponseDTO.fromEntity(saved);
    }

    @Override
    public LotResponseDTO deleteLotImage(UUID id) {

        LotEntity lot = this.findLotEntityById(id);
        assertLotAccess(lot);

        if (lot.getImageFileName() == null) {
            throw new ApplicationException(ErrorMessage.IMAGE_NOT_FOUND, id);
        }

        imageStorageService.deleteImage(lot.getImageFileName(), ImageFolder.LOTS);
        lot.setImageFileName(null);

        return LotResponseDTO.fromEntity(lotRepository.save(lot));
    }

    @Override
    public Resource loadLotImage(UUID id) {

        LotEntity lot = this.findLotEntityById(id);

        if (lot.getImageFileName() == null) {
            throw new ApplicationException(ErrorMessage.IMAGE_NOT_FOUND, id);
        }

        return imageStorageService.loadImage(lot.getImageFileName(), ImageFolder.LOTS);
    }

    private Specification<LotEntity> allowedLotsSpecification() {

        Specification<LotEntity> spec = (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(LotSpecifications.belongsToCompany(companyFilter));
        }

        return spec;
    }

    private PageResponse<LotResponseDTO> toPageResponse(Page<LotEntity> result) {

        return new PageResponse<>(
                result.getContent()
                        .stream()
                        .map(LotResponseDTO::fromEntity)
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    private void assertLotAccess(LotEntity lot) {
        currentUserService.assertCompanyAccess(lot.getOriginCompany().getId());
    }

    private ProductEntity findProductOrThrow(UUID productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.PRODUCT_NOT_FOUND_ID, productId));
    }

    private CompanyEntity findCompanyOrThrow(UUID companyId) {
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.COMPANY_NOT_FOUND_ID, companyId));
    }

    private UserEntity findCurrentUserEntity() {
        UUID userId = currentUserService.getCurrentUserId();
        return userRepository.findById(userId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.USER_NOT_FOUND_ID, userId));
    }

    private void validateDates(LocalDate manufactureDate, LocalDate expirationDate) {
        if (manufactureDate != null && expirationDate != null && expirationDate.isBefore(manufactureDate)) {
            throw new ApplicationException(ErrorMessage.INVALID_DATE_RANGE, expirationDate);
        }
    }

    private void verifyLotCodeUniqueness(UUID originCompanyId, String lotCode, UUID currentId) {
        lotRepository.findByOriginCompanyIdAndLotCode(originCompanyId, lotCode)
                .filter(lot -> !lot.getId().equals(currentId))
                .ifPresent(lot -> {
                    throw new ApplicationException(ErrorMessage.LOT_CODE_CONFLICT, lotCode);
                });
    }
}
