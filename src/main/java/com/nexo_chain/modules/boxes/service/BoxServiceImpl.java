package com.nexo_chain.modules.boxes.service;

import com.nexo_chain.modules.box_lots.entity.BoxLotEntity;
import com.nexo_chain.modules.box_lots.entity.BoxLotId;
import com.nexo_chain.modules.box_lots.repository.BoxLotRepository;
import com.nexo_chain.modules.boxes.dto.*;
import com.nexo_chain.modules.boxes.entity.BoxEntity;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.repository.LotRepository;
import com.nexo_chain.modules.boxes.enums.BoxStatus;
import com.nexo_chain.modules.boxes.repository.BoxRepository;
import com.nexo_chain.modules.boxes.repository.specifications.BoxSpecifications;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.enums.CompanyStatus;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.pallet_boxes.repository.PalletBoxRepository;
import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import com.nexo_chain.modules.audit_logs.service.AuditLogService;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.security.CurrentUserService;
import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class BoxServiceImpl implements BoxService {

    private final BoxRepository boxRepository;
    private final CompanyRepository companyRepository;
    private final BoxLotRepository boxLotRepository;
    private final PalletBoxRepository palletBoxRepository;
    private final LotRepository lotRepository;
    private final CurrentUserService currentUserService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public BoxResponseDTO createBox(CreateBoxDTO createBoxDTO) {

        UUID companyId = currentUserService.resolveCompanyId(createBoxDTO.companyId());
        CompanyEntity company = findActiveCompanyOrThrow(companyId);

        verifyBoxCodeUniqueness(createBoxDTO.boxCode(), null);

        BoxEntity box = new BoxEntity();
        box.setCompany(company);
        box.setBoxCode(createBoxDTO.boxCode());
        box.setStatus(createBoxDTO.status() != null ? createBoxDTO.status() : BoxStatus.OPEN);
        box.setQrToken(UUID.randomUUID());

        BoxEntity saved = boxRepository.save(box);

        if (createBoxDTO.lots() != null) {
            for (var item : createBoxDTO.lots()) {
                LotEntity lot = lotRepository.findById(item.lotId())
                        .orElseThrow(() -> new ApplicationException(ErrorMessage.LOT_NOT_FOUND_ID, item.lotId()));

                currentUserService.assertCompanyAccess(lot.getOriginCompany().getId());

                if (!lot.getOriginCompany().getId().equals(company.getId())) {
                    throw new ApplicationException(ErrorMessage.BOX_LOT_DIFFERENT_COMPANY, lot.getId());
                }

                BoxLotId id = new BoxLotId(saved.getId(), lot.getId());

                if (boxLotRepository.existsById(id)) {
                    throw new ApplicationException(ErrorMessage.BOX_LOT_CONFLICT, lot.getId());
                }

                BoxLotEntity boxLot = new BoxLotEntity();
                boxLot.setId(id);
                boxLot.setBox(saved);
                boxLot.setLot(lot);
                boxLot.setQuantity(item.quantity());

                boxLotRepository.save(boxLot);
            }
        }

        auditLogService.record(
                "BOX_CREATED",
                "BOX",
                saved.getId(),
                saved.getCompany().getId(),
                currentUserService.getCurrentUserId(),
                Map.of(
                        "boxCode", saved.getBoxCode(),
                        "status", saved.getStatus().name(),
                        "lots", createBoxDTO.lots() != null ? createBoxDTO.lots().size() : 0
                )
        );

        return BoxResponseDTO.fromEntity(saved, countLots(saved.getId()));
    }

    @Override
    @Transactional
    public BoxResponseDTO updateBox(UUID id, UpdateBoxDTO updateBoxDTO) {

        BoxEntity box = findBoxEntityById(id);
        assertBoxAccess(box);

        String previousBoxCode = box.getBoxCode();
        String previousStatus = box.getStatus().name();

        if (updateBoxDTO.boxCode() != null && !updateBoxDTO.boxCode().equals(box.getBoxCode())) {
            verifyBoxCodeUniqueness(updateBoxDTO.boxCode(), id);
            box.setBoxCode(updateBoxDTO.boxCode());
        }

        if (updateBoxDTO.status() != null) {
            box.setStatus(updateBoxDTO.status());
        }

        BoxEntity saved = boxRepository.save(box);

        if (updateBoxDTO.lots() != null) {
            boxLotRepository.deleteAllByBoxId(saved.getId());
            boxLotRepository.flush();

            for (var item : updateBoxDTO.lots()) {
                LotEntity lot = lotRepository.findById(item.lotId())
                        .orElseThrow(() -> new ApplicationException(ErrorMessage.LOT_NOT_FOUND_ID, item.lotId()));

                currentUserService.assertCompanyAccess(lot.getOriginCompany().getId());

                if (!lot.getOriginCompany().getId().equals(saved.getCompany().getId())) {
                    throw new ApplicationException(ErrorMessage.BOX_LOT_DIFFERENT_COMPANY, lot.getId());
                }

                BoxLotId boxLotId = new BoxLotId(saved.getId(), lot.getId());

                if (boxLotRepository.existsById(boxLotId)) {
                    throw new ApplicationException(ErrorMessage.BOX_LOT_CONFLICT, lot.getId());
                }

                BoxLotEntity boxLot = new BoxLotEntity();
                boxLot.setId(boxLotId);
                boxLot.setBox(saved);
                boxLot.setLot(lot);
                boxLot.setQuantity(item.quantity());

                boxLotRepository.save(boxLot);
            }
        }

        auditLogService.record(
                "BOX_UPDATED",
                "BOX",
                saved.getId(),
                saved.getCompany().getId(),
                currentUserService.getCurrentUserId(),
                Map.of(
                        "previousBoxCode", previousBoxCode,
                        "boxCode", saved.getBoxCode(),
                        "previousStatus", previousStatus,
                        "status", saved.getStatus().name()
                )
        );

        return BoxResponseDTO.fromEntity(saved, countLots(saved.getId()));
    }

    @Override
    public PageResponse<BoxResponseDTO> findAllBoxes(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("boxCode").ascending());
        Page<BoxEntity> result = boxRepository.findAll(allowedBoxesSpecification(), pageable);

        return toPageResponse(result);
    }

    @Override
    public PageResponse<BoxResponseDTO> searchBoxes(BoxSearchParams params) {

        Specification<BoxEntity> spec = Specification
                .where(BoxSpecifications.hasSearchTerm(params.searchTerm()))
                .and(BoxSpecifications.hasStatus(params.status()));

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(BoxSpecifications.belongsToCompany(companyFilter));
        }

        Sort sort = Sort.by(
                params.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC,
                "boxCode"
        );

        Pageable pageable = PageRequest.of(params.page(), params.size(), sort);
        Page<BoxEntity> result = boxRepository.findAll(spec, pageable);

        return toPageResponse(result);
    }

    @Override
    public BoxResponseDTO findBoxById(UUID id) {

        BoxEntity box = findBoxEntityById(id);
        assertBoxAccess(box);

        return BoxResponseDTO.fromEntity(box, countLots(box.getId()));
    }

    @Override
    public BoxEntity findBoxEntityById(UUID id) {

        return boxRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.BOX_NOT_FOUND_ID, id));
    }

    @Override
    @Transactional
    public void deleteBox(UUID id) {

        BoxEntity box = findBoxEntityById(id);
        assertBoxAccess(box);

        UUID companyId = box.getCompany().getId();
        String boxCode = box.getBoxCode();

        // Cascades: remove packaging links and pallet link. Lots and pallets themselves remain.
        boxLotRepository.deleteAllByBoxId(id);
        palletBoxRepository.deleteAllByBoxId(id);

        boxRepository.deleteById(id);

        auditLogService.record(
                "BOX_DELETED",
                "BOX",
                id,
                companyId,
                currentUserService.getCurrentUserId(),
                Map.of("boxCode", boxCode)
        );
    }

    private Specification<BoxEntity> allowedBoxesSpecification() {

        Specification<BoxEntity> spec = (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(BoxSpecifications.belongsToCompany(companyFilter));
        }

        return spec;
    }

    private PageResponse<BoxResponseDTO> toPageResponse(Page<BoxEntity> result) {

        return new PageResponse<>(
                result.getContent()
                        .stream()
                        .map(box -> BoxResponseDTO.fromEntity(box, boxLotRepository.countByBoxId(box.getId())))
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    private long countLots(UUID boxId) {
        return boxLotRepository.countByBoxId(boxId);
    }

    private void assertBoxAccess(BoxEntity box) {
        currentUserService.assertCompanyAccess(box.getCompany().getId());
    }

    private CompanyEntity findActiveCompanyOrThrow(UUID companyId) {

        CompanyEntity company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.COMPANY_NOT_FOUND_ID, companyId));

        if (!CompanyStatus.ACTIVE.equals(company.getStatus())) {
            throw new ApplicationException(ErrorMessage.COMPANY_INACTIVE, companyId);
        }

        return company;
    }

    private void verifyBoxCodeUniqueness(String boxCode, UUID currentId) {
        boxRepository.findByBoxCode(boxCode)
                .filter(box -> !box.getId().equals(currentId))
                .ifPresent(box -> {
                    throw new ApplicationException(ErrorMessage.BOX_CODE_CONFLICT, boxCode);
                });
    }
}
