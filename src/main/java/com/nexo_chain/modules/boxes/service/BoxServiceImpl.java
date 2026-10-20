package com.nexo_chain.modules.boxes.service;

import com.nexo_chain.modules.box_lots.repository.BoxLotRepository;
import com.nexo_chain.modules.boxes.dto.*;
import com.nexo_chain.modules.boxes.entity.BoxEntity;
import com.nexo_chain.modules.boxes.enums.BoxStatus;
import com.nexo_chain.modules.boxes.repository.BoxRepository;
import com.nexo_chain.modules.boxes.repository.specifications.BoxSpecifications;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.enums.CompanyStatus;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.pallet_boxes.repository.PalletBoxRepository;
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

import java.util.UUID;

@Service
@AllArgsConstructor
public class BoxServiceImpl implements BoxService {

    private final BoxRepository boxRepository;
    private final CompanyRepository companyRepository;
    private final BoxLotRepository boxLotRepository;
    private final PalletBoxRepository palletBoxRepository;
    private final CurrentUserService currentUserService;

    @Override
    public BoxResponseDTO createBox(CreateBoxDTO createBoxDTO) {

        UUID companyId = currentUserService.resolveCompanyId(createBoxDTO.companyId());
        CompanyEntity company = findActiveCompanyOrThrow(companyId);

        verifyBoxCodeUniqueness(createBoxDTO.boxCode(), null);

        BoxEntity box = new BoxEntity();
        box.setCompany(company);
        box.setBoxCode(createBoxDTO.boxCode());
        box.setStatus(createBoxDTO.status() != null ? createBoxDTO.status() : BoxStatus.OPEN);
        box.setQrToken(UUID.randomUUID());

        return BoxResponseDTO.fromEntity(boxRepository.save(box));
    }

    @Override
    public BoxResponseDTO updateBox(UUID id, UpdateBoxDTO updateBoxDTO) {

        BoxEntity box = findBoxEntityById(id);
        assertBoxAccess(box);

        if (updateBoxDTO.boxCode() != null && !updateBoxDTO.boxCode().equals(box.getBoxCode())) {
            verifyBoxCodeUniqueness(updateBoxDTO.boxCode(), id);
            box.setBoxCode(updateBoxDTO.boxCode());
        }

        if (updateBoxDTO.status() != null) {
            box.setStatus(updateBoxDTO.status());
        }

        return BoxResponseDTO.fromEntity(boxRepository.save(box));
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

        return BoxResponseDTO.fromEntity(box);
    }

    @Override
    public BoxEntity findBoxEntityById(UUID id) {

        return boxRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.BOX_NOT_FOUND_ID, id));
    }

    @Override
    public void deleteBox(UUID id) {

        BoxEntity box = findBoxEntityById(id);
        assertBoxAccess(box);

        if (boxLotRepository.existsByBoxId(id)) {
            throw new ApplicationException(ErrorMessage.BOX_HAS_LOTS, id);
        }

        if (palletBoxRepository.existsByBoxId(id)) {
            throw new ApplicationException(ErrorMessage.BOX_HAS_PALLET, id);
        }

        boxRepository.deleteById(id);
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
                        .map(BoxResponseDTO::fromEntity)
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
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
