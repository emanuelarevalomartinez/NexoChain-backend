package com.nexo_chain.modules.transformations.service;

import com.nexo_chain.modules.audit_logs.service.AuditLogService;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.enums.CompanyStatus;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.inventory.dto.CreateInventoryAdjustmentDTO;
import com.nexo_chain.modules.inventory.repository.InventoryBalanceRepository;
import com.nexo_chain.modules.inventory.service.InventoryService;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.enums.LotQuality;
import com.nexo_chain.modules.lots.enums.LotStatus;
import com.nexo_chain.modules.lots.repository.LotRepository;
import com.nexo_chain.modules.products.entity.ProductEntity;
import com.nexo_chain.modules.products.repository.ProductRepository;
import com.nexo_chain.modules.transformation_inputs.entity.TransformationInputEntity;
import com.nexo_chain.modules.transformation_inputs.repository.TransformationInputRepository;
import com.nexo_chain.modules.transformation_outputs.entity.TransformationOutputEntity;
import com.nexo_chain.modules.transformation_outputs.repository.TransformationOutputRepository;
import com.nexo_chain.modules.transformations.dto.*;
import com.nexo_chain.modules.transformations.entity.TransformationEntity;
import com.nexo_chain.modules.transformations.enums.TransformationStatus;
import com.nexo_chain.modules.transformations.repository.TransformationRepository;
import com.nexo_chain.modules.transformations.repository.specifications.TransformationSpecifications;
import com.nexo_chain.modules.users.entity.UserEntity;
import com.nexo_chain.modules.users.repository.UserRepository;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@AllArgsConstructor
public class TransformationServiceImpl implements TransformationService {

    private final TransformationRepository transformationRepository;
    private final TransformationInputRepository transformationInputRepository;
    private final TransformationOutputRepository transformationOutputRepository;
    private final CompanyRepository companyRepository;
    private final ProductRepository productRepository;
    private final LotRepository lotRepository;
    private final InventoryBalanceRepository inventoryBalanceRepository;
    private final UserRepository userRepository;
    private final InventoryService inventoryService;
    private final CurrentUserService currentUserService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public TransformationResponseDTO createTransformation(CreateTransformationDTO createTransformationDTO) {

        UUID companyId = currentUserService.resolveCompanyId(createTransformationDTO.companyId());
        CompanyEntity company = findActiveCompanyOrThrow(companyId);

        if (createTransformationDTO.inputs() == null || createTransformationDTO.inputs().isEmpty()) {
            throw new ApplicationException(ErrorMessage.TRANSFORMATION_INPUTS_REQUIRED, companyId);
        }

        if (createTransformationDTO.outputs() == null || createTransformationDTO.outputs().isEmpty()) {
            throw new ApplicationException(ErrorMessage.TRANSFORMATION_OUTPUTS_REQUIRED, companyId);
        }

        UUID currentUserId = currentUserService.getCurrentUserId();
        UserEntity performer = findUserOrThrow(currentUserId);

        TransformationEntity transformation = new TransformationEntity();
        transformation.setTransformationCode(resolveCode(createTransformationDTO.transformationCode()));
        transformation.setCompany(company);
        transformation.setPerformedBy(performer);
        transformation.setTransformationType(createTransformationDTO.transformationType());
        transformation.setDescription(createTransformationDTO.description());
        transformation.setStatus(TransformationStatus.COMPLETED);
        transformation.setPerformedAt(createTransformationDTO.performedAt() != null
                ? createTransformationDTO.performedAt() : LocalDateTime.now());

        TransformationEntity saved = transformationRepository.saveAndFlush(transformation);

        Set<UUID> inputLots = new HashSet<>();

        for (CreateTransformationInputDTO inputDTO : createTransformationDTO.inputs()) {

            if (!inputLots.add(inputDTO.lotId())) {
                throw new ApplicationException(ErrorMessage.TRANSFORMATION_INPUT_CONFLICT, inputDTO.lotId());
            }

            LotEntity lot = findLotOrThrow(inputDTO.lotId());
            assertLotInCompanyInventory(company, lot);

            if (LotStatus.BLOCKED.equals(lot.getStatus()) || LotStatus.RECALLED.equals(lot.getStatus())) {
                throw new ApplicationException(ErrorMessage.LOT_NOT_AVAILABLE, lot.getId());
            }

            BigDecimal available = inventoryService.getAvailableQuantity(company.getId(), lot.getId());

            if (available.compareTo(inputDTO.quantityConsumed()) < 0) {
                throw new ApplicationException(ErrorMessage.INSUFFICIENT_STOCK, lot.getId());
            }

            TransformationInputEntity input = new TransformationInputEntity();
            input.setTransformation(saved);
            input.setLot(lot);
            input.setQuantityConsumed(inputDTO.quantityConsumed());
            transformationInputRepository.save(input);

            inventoryService.registerTransformationConsumption(
                    company,
                    lot,
                    inputDTO.quantityConsumed(),
                    saved.getId(),
                    "Transformation " + saved.getTransformationCode(),
                    currentUserId
            );
        }

        for (CreateTransformationOutputDTO outputDTO : createTransformationDTO.outputs()) {

            ProductEntity product = findProductOrThrow(outputDTO.productId());

            if (!product.getCompany().getId().equals(company.getId())) {
                throw new ApplicationException(ErrorMessage.PRODUCT_DIFFERENT_COMPANY, product.getId());
            }

            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new ApplicationException(ErrorMessage.PRODUCT_INACTIVE, product.getId());
            }

            if (lotRepository.findByOriginCompanyIdAndLotCode(company.getId(), outputDTO.lotCode()).isPresent()) {
                throw new ApplicationException(
                        ErrorMessage.TRANSFORMATION_OUTPUT_LOT_CONFLICT, outputDTO.lotCode());
            }

            if (outputDTO.manufactureDate() != null && outputDTO.expirationDate() != null
                    && outputDTO.expirationDate().isBefore(outputDTO.manufactureDate())) {
                throw new ApplicationException(ErrorMessage.INVALID_DATE_RANGE, outputDTO.expirationDate());
            }

            LotEntity outputLot = new LotEntity();
            outputLot.setProduct(product);
            outputLot.setOriginCompany(company);
            outputLot.setPreviousCompany(null);
            outputLot.setLotCode(outputDTO.lotCode());
            outputLot.setQrToken(UUID.randomUUID());
            outputLot.setStatus(LotStatus.ACTIVE);
            outputLot.setQuality(outputDTO.quality() != null ? outputDTO.quality() : LotQuality.STANDARD);
            outputLot.setInitialQuantity(outputDTO.quantityProduced());
            outputLot.setManufactureDate(outputDTO.manufactureDate());
            outputLot.setExpirationDate(outputDTO.expirationDate());
            outputLot.setCreatedBy(performer);

            LotEntity savedLot = lotRepository.saveAndFlush(outputLot);

            TransformationOutputEntity output = new TransformationOutputEntity();
            output.setTransformation(saved);
            output.setLot(savedLot);
            output.setQuantityProduced(outputDTO.quantityProduced());
            transformationOutputRepository.save(output);

            inventoryService.registerTransformationOutput(
                    company,
                    savedLot,
                    outputDTO.quantityProduced(),
                    saved.getId(),
                    "Transformation " + saved.getTransformationCode(),
                    currentUserId
            );
        }

        audit("TRANSFORMATION_CREATED", saved, currentUserId, Map.of(
                "transformationCode", saved.getTransformationCode(),
                "inputs", createTransformationDTO.inputs().size(),
                "outputs", createTransformationDTO.outputs().size()
        ));

        return toResponse(saved);
    }

    @Override
    @Transactional
    public TransformationResponseDTO cancelTransformation(UUID id) {

        TransformationEntity transformation = findTransformationEntityById(id);
        currentUserService.assertCompanyAccess(transformation.getCompany().getId());

        if (TransformationStatus.CANCELLED.equals(transformation.getStatus())) {
            throw new ApplicationException(ErrorMessage.TRANSFORMATION_ALREADY_CANCELLED, id);
        }

        UUID currentUserId = currentUserService.getCurrentUserId();
        String notes = "Cancellation of transformation " + transformation.getTransformationCode();

        for (TransformationInputEntity input : transformationInputRepository.findAllByTransformationId(id)) {
            inventoryService.registerAdjustment(new CreateInventoryAdjustmentDTO(
                    transformation.getCompany().getId(),
                    input.getLot().getId(),
                    input.getQuantityConsumed(),
                    notes + " - restore input"
            ));
        }

        for (TransformationOutputEntity output : transformationOutputRepository.findAllByTransformationId(id)) {
            inventoryService.registerAdjustment(new CreateInventoryAdjustmentDTO(
                    transformation.getCompany().getId(),
                    output.getLot().getId(),
                    output.getQuantityProduced().negate(),
                    notes + " - remove output"
            ));
        }

        transformation.setStatus(TransformationStatus.CANCELLED);
        TransformationEntity saved = transformationRepository.saveAndFlush(transformation);

        audit("TRANSFORMATION_CANCELLED", saved, currentUserId, Map.of(
                "transformationCode", saved.getTransformationCode()
        ));

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TransformationResponseDTO findTransformationById(UUID id) {

        TransformationEntity transformation = findTransformationEntityById(id);
        currentUserService.assertCompanyAccess(transformation.getCompany().getId());

        return toResponse(transformation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransformationInputResponseDTO> findInputs(UUID transformationId) {

        TransformationEntity transformation = findTransformationEntityById(transformationId);
        currentUserService.assertCompanyAccess(transformation.getCompany().getId());

        return transformationInputRepository.findAllByTransformationId(transformationId)
                .stream()
                .map(TransformationInputResponseDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransformationOutputResponseDTO> findOutputs(UUID transformationId) {

        TransformationEntity transformation = findTransformationEntityById(transformationId);
        currentUserService.assertCompanyAccess(transformation.getCompany().getId());

        return transformationOutputRepository.findAllByTransformationId(transformationId)
                .stream()
                .map(TransformationOutputResponseDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TransformationResponseDTO> findAllTransformations(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("performedAt").descending());
        Page<TransformationEntity> result =
                transformationRepository.findAll(allowedTransformationsSpecification(), pageable);

        return toPageResponse(result);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TransformationResponseDTO> searchTransformations(TransformationSearchParams params) {

        Specification<TransformationEntity> spec = Specification
                .where(TransformationSpecifications.hasSearchTerm(params.searchTerm()))
                .and(TransformationSpecifications.hasType(params.type()))
                .and(TransformationSpecifications.hasStatus(params.status()));

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(TransformationSpecifications.belongsToCompany(companyFilter));
        }

        Sort sort = Sort.by(
                params.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC,
                "performedAt"
        );

        Pageable pageable = PageRequest.of(params.page(), params.size(), sort);
        Page<TransformationEntity> result = transformationRepository.findAll(spec, pageable);

        return toPageResponse(result);
    }

    private Specification<TransformationEntity> allowedTransformationsSpecification() {

        Specification<TransformationEntity> spec =
                (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(TransformationSpecifications.belongsToCompany(companyFilter));
        }

        return spec;
    }

    private PageResponse<TransformationResponseDTO> toPageResponse(Page<TransformationEntity> result) {

        return new PageResponse<>(
                result.getContent()
                        .stream()
                        .map(this::toResponse)
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    private TransformationResponseDTO toResponse(TransformationEntity transformation) {

        List<TransformationInputResponseDTO> inputs = transformationInputRepository
                .findAllByTransformationId(transformation.getId())
                .stream()
                .map(TransformationInputResponseDTO::fromEntity)
                .toList();

        List<TransformationOutputResponseDTO> outputs = transformationOutputRepository
                .findAllByTransformationId(transformation.getId())
                .stream()
                .map(TransformationOutputResponseDTO::fromEntity)
                .toList();

        return TransformationResponseDTO.fromEntity(transformation, inputs, outputs);
    }

    private void assertLotInCompanyInventory(CompanyEntity company, LotEntity lot) {

        boolean belongsToCompany = lot.getOriginCompany().getId().equals(company.getId());
        boolean hasBalance = inventoryBalanceRepository.existsByCompanyIdAndLotId(company.getId(), lot.getId());

        if (!belongsToCompany && !hasBalance) {
            throw new ApplicationException(ErrorMessage.LOT_NOT_IN_COMPANY_INVENTORY, lot.getId());
        }
    }

    private TransformationEntity findTransformationEntityById(UUID id) {
        return transformationRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.TRANSFORMATION_NOT_FOUND_ID, id));
    }

    private CompanyEntity findActiveCompanyOrThrow(UUID id) {

        CompanyEntity company = companyRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.COMPANY_NOT_FOUND_ID, id));

        if (!CompanyStatus.ACTIVE.equals(company.getStatus())) {
            throw new ApplicationException(ErrorMessage.COMPANY_INACTIVE, id);
        }

        return company;
    }

    private ProductEntity findProductOrThrow(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.PRODUCT_NOT_FOUND_ID, id));
    }

    private LotEntity findLotOrThrow(UUID id) {
        return lotRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.LOT_NOT_FOUND_ID, id));
    }

    private UserEntity findUserOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.USER_NOT_FOUND_ID, id));
    }

    private String resolveCode(String requestedCode) {

        if (requestedCode != null && !requestedCode.isBlank()) {
            transformationRepository.findByTransformationCode(requestedCode).ifPresent(existing -> {
                throw new ApplicationException(ErrorMessage.TRANSFORMATION_CODE_CONFLICT, requestedCode);
            });
            return requestedCode;
        }

        for (int attempt = 0; attempt < 5; attempt++) {
            String generated = "TRF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            if (transformationRepository.findByTransformationCode(generated).isEmpty()) {
                return generated;
            }
        }

        throw new ApplicationException(ErrorMessage.TRANSFORMATION_CODE_CONFLICT, "generated");
    }

    private void audit(String action, TransformationEntity transformation, UUID userId,
                       Map<String, Object> details) {
        auditLogService.record(
                action,
                "TRANSFORMATION",
                transformation.getId(),
                transformation.getCompany() != null ? transformation.getCompany().getId() : null,
                userId,
                details
        );
    }
}
