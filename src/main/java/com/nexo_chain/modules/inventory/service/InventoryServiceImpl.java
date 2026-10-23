package com.nexo_chain.modules.inventory.service;

import com.nexo_chain.modules.audit_logs.service.AuditLogService;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.inventory.dto.CreateInventoryAdjustmentDTO;
import com.nexo_chain.modules.inventory.dto.InventoryBalanceResponseDTO;
import com.nexo_chain.modules.inventory.dto.InventoryMovementResponseDTO;
import com.nexo_chain.modules.inventory.dto.InventorySearchParams;
import com.nexo_chain.modules.inventory.entity.InventoryBalanceEntity;
import com.nexo_chain.modules.inventory.entity.InventoryMovementEntity;
import com.nexo_chain.modules.inventory.enums.InventoryMovementType;
import com.nexo_chain.modules.inventory.repository.InventoryBalanceRepository;
import com.nexo_chain.modules.inventory.repository.InventoryMovementRepository;
import com.nexo_chain.modules.inventory.repository.specifications.InventoryBalanceSpecifications;
import com.nexo_chain.modules.inventory.repository.specifications.InventoryMovementSpecifications;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.repository.LotRepository;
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
import java.util.UUID;

@Service
@AllArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryMovementRepository inventoryMovementRepository;
    private final InventoryBalanceRepository inventoryBalanceRepository;
    private final LotRepository lotRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public void registerLotCreated(LotEntity lot, UUID createdBy) {
        applyMovement(
                lot.getOriginCompany(),
                lot,
                InventoryMovementType.LOT_CREATED,
                lot.getInitialQuantity(),
                null,
                null,
                null,
                "Initial lot quantity",
                createdBy
        );
    }

    @Override
    @Transactional
    public void registerAdjustment(CreateInventoryAdjustmentDTO createInventoryAdjustmentDTO) {

        LotEntity lot = lotRepository.findById(createInventoryAdjustmentDTO.lotId())
                .orElseThrow(() -> new ApplicationException(
                        ErrorMessage.LOT_NOT_FOUND_ID, createInventoryAdjustmentDTO.lotId()));

        UUID requestedCompanyId = createInventoryAdjustmentDTO.companyId();
        UUID companyId = requestedCompanyId != null
                ? requestedCompanyId
                : (currentUserService.isSuperAdmin()
                        ? lot.getOriginCompany().getId()
                        : currentUserService.requireCurrentCompanyId());

        currentUserService.assertCompanyAccess(companyId);

        if (!lot.getOriginCompany().getId().equals(companyId)
                && !inventoryBalanceRepository.existsByCompanyIdAndLotId(companyId, lot.getId())) {
            throw new ApplicationException(ErrorMessage.LOT_NOT_IN_COMPANY_INVENTORY, lot.getId());
        }

        CompanyEntity company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.COMPANY_NOT_FOUND_ID, companyId));

        UUID currentUserId = currentUserService.getCurrentUserId();

        applyMovement(
                company,
                lot,
                InventoryMovementType.ADJUSTMENT,
                createInventoryAdjustmentDTO.quantity(),
                null,
                null,
                null,
                createInventoryAdjustmentDTO.notes(),
                currentUserId
        );

        java.util.Map<String, Object> details = new java.util.LinkedHashMap<>();
        details.put("lotId", lot.getId());
        details.put("lotCode", lot.getLotCode());
        details.put("quantity", createInventoryAdjustmentDTO.quantity());
        details.put("notes", createInventoryAdjustmentDTO.notes());

        auditLogService.record(
                "INVENTORY_ADJUSTED",
                "INVENTORY_MOVEMENT",
                lot.getId(),
                company.getId(),
                currentUserId,
                details
        );
    }

    @Override
    @Transactional
    public void registerDispatchOut(CompanyEntity company, LotEntity lot, BigDecimal quantity,
                                    UUID shipmentId, String notes, UUID createdBy) {
        applyMovement(
                company, lot, InventoryMovementType.DISPATCH_OUT, quantity.negate(),
                shipmentId, null, null, notes, createdBy
        );
    }

    @Override
    @Transactional
    public void registerReceiptIn(CompanyEntity company, LotEntity lot, BigDecimal quantity,
                                  UUID receiptId, String notes, UUID createdBy) {
        applyMovement(
                company, lot, InventoryMovementType.RECEIPT_IN, quantity,
                null, receiptId, null, notes, createdBy
        );
    }

    @Override
    @Transactional
    public void registerTransformationConsumption(CompanyEntity company, LotEntity lot, BigDecimal quantity,
                                                  UUID transformationId, String notes, UUID createdBy) {
        applyMovement(
                company, lot, InventoryMovementType.TRANSFORMATION_CONSUMPTION, quantity.negate(),
                null, null, transformationId, notes, createdBy
        );
    }

    @Override
    @Transactional
    public void registerTransformationOutput(CompanyEntity company, LotEntity lot, BigDecimal quantity,
                                             UUID transformationId, String notes, UUID createdBy) {
        applyMovement(
                company, lot, InventoryMovementType.TRANSFORMATION_OUTPUT, quantity,
                null, null, transformationId, notes, createdBy
        );
    }

    @Override
    public BigDecimal getAvailableQuantity(UUID companyId, UUID lotId) {
        return inventoryBalanceRepository.findByCompanyIdAndLotId(companyId, lotId)
                .map(InventoryBalanceEntity::getQuantityAvailable)
                .orElse(BigDecimal.ZERO);
    }

    @Override
    public boolean hasMovements(UUID lotId) {
        return inventoryMovementRepository.existsByLotId(lotId);
    }

    @Override
    public boolean hasMovementsForShipment(UUID shipmentId) {
        return inventoryMovementRepository.existsByShipmentId(shipmentId);
    }

    @Override
    public boolean hasMovementsForReceipt(UUID receiptId) {
        return inventoryMovementRepository.existsByReceiptId(receiptId);
    }

    @Override
    public boolean hasMovementsForTransformation(UUID transformationId) {
        return inventoryMovementRepository.existsByTransformationId(transformationId);
    }

    @Override
    public PageResponse<InventoryBalanceResponseDTO> findAllBalances(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("updatedAt").descending());
        Page<InventoryBalanceEntity> result =
                inventoryBalanceRepository.findAll(allowedBalancesSpecification(), pageable);

        return toBalancePageResponse(result);
    }

    @Override
    public PageResponse<InventoryBalanceResponseDTO> searchBalances(InventorySearchParams params) {

        Specification<InventoryBalanceEntity> spec =
                Specification.where(InventoryBalanceSpecifications.hasSearchTerm(params.searchTerm()));

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(InventoryBalanceSpecifications.belongsToCompany(companyFilter));
        }

        Sort sort = Sort.by(
                params.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC,
                "updatedAt"
        );

        Pageable pageable = PageRequest.of(params.page(), params.size(), sort);
        Page<InventoryBalanceEntity> result = inventoryBalanceRepository.findAll(spec, pageable);

        return toBalancePageResponse(result);
    }

    @Override
    public PageResponse<InventoryMovementResponseDTO> findAllMovements(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<InventoryMovementEntity> result =
                inventoryMovementRepository.findAll(allowedMovementsSpecification(), pageable);

        return toMovementPageResponse(result);
    }

    @Override
    public PageResponse<InventoryMovementResponseDTO> searchMovements(InventorySearchParams params) {

        Specification<InventoryMovementEntity> spec =
                Specification.where(InventoryMovementSpecifications.hasSearchTerm(params.searchTerm()));

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(InventoryMovementSpecifications.belongsToCompany(companyFilter));
        }

        Sort sort = Sort.by(
                params.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC,
                "createdAt"
        );

        Pageable pageable = PageRequest.of(params.page(), params.size(), sort);
        Page<InventoryMovementEntity> result = inventoryMovementRepository.findAll(spec, pageable);

        return toMovementPageResponse(result);
    }

    private void applyMovement(
            CompanyEntity company,
            LotEntity lot,
            InventoryMovementType movementType,
            BigDecimal quantity,
            UUID shipmentId,
            UUID receiptId,
            UUID transformationId,
            String notes,
            UUID createdBy
    ) {

        validateMovement(movementType, quantity, shipmentId, receiptId, transformationId, notes);

        UserEntity user = createdBy != null
                ? userRepository.findById(createdBy).orElse(null)
                : null;

        InventoryMovementEntity movement = new InventoryMovementEntity();
        movement.setCompany(company);
        movement.setLot(lot);
        movement.setMovementType(movementType);
        movement.setQuantity(quantity);
        movement.setShipmentId(shipmentId);
        movement.setReceiptId(receiptId);
        movement.setTransformationId(transformationId);
        movement.setNotes(notes);
        movement.setCreatedBy(user);

        inventoryMovementRepository.save(movement);

        InventoryBalanceEntity balance = inventoryBalanceRepository
                .findByCompanyIdAndLotId(company.getId(), lot.getId())
                .orElseGet(() -> {
                    InventoryBalanceEntity newBalance = new InventoryBalanceEntity();
                    newBalance.setCompany(company);
                    newBalance.setLot(lot);
                    newBalance.setQuantityAvailable(BigDecimal.ZERO);
                    return newBalance;
                });

        BigDecimal newQuantity = balance.getQuantityAvailable().add(quantity);

        if (newQuantity.signum() < 0) {
            throw new ApplicationException(ErrorMessage.INSUFFICIENT_STOCK, lot.getId());
        }

        balance.setQuantityAvailable(newQuantity);
        inventoryBalanceRepository.save(balance);
    }

    private void validateMovement(
            InventoryMovementType movementType,
            BigDecimal quantity,
            UUID shipmentId,
            UUID receiptId,
            UUID transformationId,
            String notes
    ) {

        if (quantity == null || quantity.signum() == 0) {
            throw new ApplicationException(ErrorMessage.INVENTORY_MOVEMENT_INVALID_SIGN, movementType);
        }

        switch (movementType) {
            case LOT_CREATED, RECEIPT_IN, TRANSFORMATION_OUTPUT -> {
                if (quantity.signum() < 0) {
                    throw new ApplicationException(ErrorMessage.INVENTORY_MOVEMENT_INVALID_SIGN, movementType);
                }
            }
            case DISPATCH_OUT, TRANSFORMATION_CONSUMPTION -> {
                if (quantity.signum() > 0) {
                    throw new ApplicationException(ErrorMessage.INVENTORY_MOVEMENT_INVALID_SIGN, movementType);
                }
            }
            case ADJUSTMENT -> {
                if (notes == null || notes.isBlank()) {
                    throw new ApplicationException(ErrorMessage.INVENTORY_REFERENCE_REQUIRED, movementType);
                }
            }
        }

        if (movementType == InventoryMovementType.DISPATCH_OUT && shipmentId == null) {
            throw new ApplicationException(ErrorMessage.INVENTORY_REFERENCE_REQUIRED, movementType);
        }

        if (movementType == InventoryMovementType.RECEIPT_IN && receiptId == null) {
            throw new ApplicationException(ErrorMessage.INVENTORY_REFERENCE_REQUIRED, movementType);
        }

        if ((movementType == InventoryMovementType.TRANSFORMATION_CONSUMPTION
                || movementType == InventoryMovementType.TRANSFORMATION_OUTPUT)
                && transformationId == null) {
            throw new ApplicationException(ErrorMessage.INVENTORY_REFERENCE_REQUIRED, movementType);
        }
    }

    private Specification<InventoryBalanceEntity> allowedBalancesSpecification() {

        Specification<InventoryBalanceEntity> spec =
                (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(InventoryBalanceSpecifications.belongsToCompany(companyFilter));
        }

        return spec;
    }

    private Specification<InventoryMovementEntity> allowedMovementsSpecification() {

        Specification<InventoryMovementEntity> spec =
                (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(InventoryMovementSpecifications.belongsToCompany(companyFilter));
        }

        return spec;
    }

    private PageResponse<InventoryBalanceResponseDTO> toBalancePageResponse(Page<InventoryBalanceEntity> result) {

        return new PageResponse<>(
                result.getContent()
                        .stream()
                        .map(InventoryBalanceResponseDTO::fromEntity)
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    private PageResponse<InventoryMovementResponseDTO> toMovementPageResponse(Page<InventoryMovementEntity> result) {

        return new PageResponse<>(
                result.getContent()
                        .stream()
                        .map(InventoryMovementResponseDTO::fromEntity)
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }
}
