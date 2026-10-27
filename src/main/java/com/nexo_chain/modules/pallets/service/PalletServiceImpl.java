package com.nexo_chain.modules.pallets.service;

import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.enums.CompanyStatus;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.pallets.dto.*;
import com.nexo_chain.modules.pallets.entity.PalletEntity;
import com.nexo_chain.modules.pallets.enums.PalletStatus;
import com.nexo_chain.modules.pallet_boxes.repository.PalletBoxRepository;
import com.nexo_chain.modules.audit_logs.service.AuditLogService;
import com.nexo_chain.modules.pallets.repository.PalletRepository;
import com.nexo_chain.modules.pallets.repository.specifications.PalletSpecifications;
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

import java.util.Map;

import java.util.UUID;

@Service
@AllArgsConstructor
public class PalletServiceImpl implements PalletService {

    private final PalletRepository palletRepository;
    private final CompanyRepository companyRepository;
    private final PalletBoxRepository palletBoxRepository;
    private final CurrentUserService currentUserService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public PalletResponseDTO createPallet(CreatePalletDTO createPalletDTO) {

        UUID companyId = currentUserService.resolveCompanyId(createPalletDTO.companyId());
        CompanyEntity company = findActiveCompanyOrThrow(companyId);

        verifyPalletCodeUniqueness(createPalletDTO.palletCode(), null);

        PalletEntity pallet = new PalletEntity();
        pallet.setCompany(company);
        pallet.setPalletCode(createPalletDTO.palletCode());
        pallet.setStatus(createPalletDTO.status() != null ? createPalletDTO.status() : PalletStatus.OPEN);
        pallet.setQrToken(UUID.randomUUID());

        PalletEntity saved = palletRepository.save(pallet);

        auditLogService.record(
                "PALLET_CREATED",
                "PALLET",
                saved.getId(),
                saved.getCompany().getId(),
                currentUserService.getCurrentUserId(),
                Map.of(
                        "palletCode", saved.getPalletCode(),
                        "status", saved.getStatus().name()
                )
        );

        return PalletResponseDTO.fromEntity(saved);
    }

    @Override
    @Transactional
    public PalletResponseDTO updatePallet(UUID id, UpdatePalletDTO updatePalletDTO) {

        PalletEntity pallet = findPalletEntityById(id);
        assertPalletAccess(pallet);

        String previousPalletCode = pallet.getPalletCode();
        String previousStatus = pallet.getStatus().name();

        if (updatePalletDTO.palletCode() != null
                && !updatePalletDTO.palletCode().equals(pallet.getPalletCode())) {
            verifyPalletCodeUniqueness(updatePalletDTO.palletCode(), id);
            pallet.setPalletCode(updatePalletDTO.palletCode());
        }

        if (updatePalletDTO.status() != null) {
            pallet.setStatus(updatePalletDTO.status());
        }

        PalletEntity saved = palletRepository.save(pallet);

        auditLogService.record(
                "PALLET_UPDATED",
                "PALLET",
                saved.getId(),
                saved.getCompany().getId(),
                currentUserService.getCurrentUserId(),
                Map.of(
                        "previousPalletCode", previousPalletCode,
                        "palletCode", saved.getPalletCode(),
                        "previousStatus", previousStatus,
                        "status", saved.getStatus().name()
                )
        );

        return PalletResponseDTO.fromEntity(saved);
    }

    @Override
    public PageResponse<PalletResponseDTO> findAllPallets(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("palletCode").ascending());
        Page<PalletEntity> result = palletRepository.findAll(allowedPalletsSpecification(), pageable);

        return toPageResponse(result);
    }

    @Override
    public PageResponse<PalletResponseDTO> searchPallets(PalletSearchParams params) {

        Specification<PalletEntity> spec = Specification
                .where(PalletSpecifications.hasSearchTerm(params.searchTerm()))
                .and(PalletSpecifications.hasStatus(params.status()));

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(PalletSpecifications.belongsToCompany(companyFilter));
        }

        Sort sort = Sort.by(
                params.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC,
                "palletCode"
        );

        Pageable pageable = PageRequest.of(params.page(), params.size(), sort);
        Page<PalletEntity> result = palletRepository.findAll(spec, pageable);

        return toPageResponse(result);
    }

    @Override
    public PalletResponseDTO findPalletById(UUID id) {

        PalletEntity pallet = findPalletEntityById(id);
        assertPalletAccess(pallet);

        return PalletResponseDTO.fromEntity(pallet);
    }

    @Override
    public PalletEntity findPalletEntityById(UUID id) {

        return palletRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.PALLET_NOT_FOUND_ID, id));
    }

    @Override
    @Transactional
    public void deletePallet(UUID id) {

        PalletEntity pallet = findPalletEntityById(id);
        assertPalletAccess(pallet);

        UUID companyId = pallet.getCompany().getId();
        String palletCode = pallet.getPalletCode();

        palletBoxRepository.deleteAllByPalletId(id);

        palletRepository.deleteById(id);

        auditLogService.record(
                "PALLET_DELETED",
                "PALLET",
                id,
                companyId,
                currentUserService.getCurrentUserId(),
                Map.of("palletCode", palletCode)
        );
    }

    private Specification<PalletEntity> allowedPalletsSpecification() {

        Specification<PalletEntity> spec = (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(PalletSpecifications.belongsToCompany(companyFilter));
        }

        return spec;
    }

    private PageResponse<PalletResponseDTO> toPageResponse(Page<PalletEntity> result) {

        return new PageResponse<>(
                result.getContent()
                        .stream()
                        .map(PalletResponseDTO::fromEntity)
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    private void assertPalletAccess(PalletEntity pallet) {
        currentUserService.assertCompanyAccess(pallet.getCompany().getId());
    }

    private CompanyEntity findActiveCompanyOrThrow(UUID companyId) {

        CompanyEntity company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.COMPANY_NOT_FOUND_ID, companyId));

        if (!CompanyStatus.ACTIVE.equals(company.getStatus())) {
            throw new ApplicationException(ErrorMessage.COMPANY_INACTIVE, companyId);
        }

        return company;
    }

    private void verifyPalletCodeUniqueness(String palletCode, UUID currentId) {
        palletRepository.findByPalletCode(palletCode)
                .filter(pallet -> !pallet.getId().equals(currentId))
                .ifPresent(pallet -> {
                    throw new ApplicationException(ErrorMessage.PALLET_CODE_CONFLICT, palletCode);
                });
    }
}
