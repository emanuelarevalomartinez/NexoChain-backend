package com.nexo_chain.modules.shipments.service;

import com.nexo_chain.modules.audit_logs.service.AuditLogService;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.enums.CompanyStatus;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.inventory.repository.InventoryBalanceRepository;
import com.nexo_chain.modules.inventory.service.InventoryService;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.enums.LotStatus;
import com.nexo_chain.modules.lots.repository.LotRepository;
import com.nexo_chain.modules.receipt_items.repository.ReceiptItemRepository;
import com.nexo_chain.modules.receipts.repository.ReceiptRepository;
import com.nexo_chain.modules.shipment_items.entity.ShipmentItemEntity;
import com.nexo_chain.modules.shipment_items.repository.ShipmentItemRepository;
import com.nexo_chain.modules.shipments.dto.*;
import com.nexo_chain.modules.shipments.entity.ShipmentEntity;
import com.nexo_chain.modules.shipments.enums.ShipmentStatus;
import com.nexo_chain.modules.shipments.repository.ShipmentRepository;
import com.nexo_chain.modules.shipments.repository.specifications.ShipmentSpecifications;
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
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@AllArgsConstructor
public class ShipmentServiceImpl implements ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final ShipmentItemRepository shipmentItemRepository;
    private final ReceiptRepository receiptRepository;
    private final ReceiptItemRepository receiptItemRepository;
    private final CompanyRepository companyRepository;
    private final LotRepository lotRepository;
    private final InventoryBalanceRepository inventoryBalanceRepository;
    private final UserRepository userRepository;
    private final InventoryService inventoryService;
    private final CurrentUserService currentUserService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public ShipmentResponseDTO createShipment(CreateShipmentDTO createShipmentDTO) {

        UUID originCompanyId = currentUserService.resolveCompanyId(createShipmentDTO.originCompanyId());
        CompanyEntity originCompany = findActiveCompanyOrThrow(originCompanyId);
        CompanyEntity destinationCompany = findActiveCompanyOrThrow(createShipmentDTO.destinationCompanyId());

        if (originCompany.getId().equals(destinationCompany.getId())) {
            throw new ApplicationException(ErrorMessage.SHIPMENT_SAME_COMPANY, originCompany.getId());
        }

        CompanyEntity previousCompany = createShipmentDTO.previousCompanyId() != null
                ? findCompanyOrThrow(createShipmentDTO.previousCompanyId())
                : null;

        UserEntity creator = findCurrentUser();

        ShipmentEntity shipment = new ShipmentEntity();
        shipment.setShipmentCode(resolveCode(createShipmentDTO.shipmentCode()));
        shipment.setOriginCompany(originCompany);
        shipment.setPreviousCompany(previousCompany);
        shipment.setDestinationCompany(destinationCompany);
        shipment.setCreatedBy(creator);
        shipment.setStatus(ShipmentStatus.DRAFT);
        shipment.setNotes(createShipmentDTO.notes());

        ShipmentEntity saved = shipmentRepository.saveAndFlush(shipment);

        if (createShipmentDTO.items() != null && !createShipmentDTO.items().isEmpty()) {
            for (CreateShipmentItemDTO itemDTO : createShipmentDTO.items()) {
                createItem(saved, itemDTO);
            }
        }

        audit("SHIPMENT_CREATED", saved, creator.getId(), Map.of(
                "shipmentCode", saved.getShipmentCode()
        ));

        return toResponse(saved);
    }

    @Override
    @Transactional
    public ShipmentResponseDTO updateShipment(UUID id, UpdateShipmentDTO updateShipmentDTO) {

        ShipmentEntity shipment = findShipmentEntityForUpdate(id);
        assertOriginAccess(shipment);
        assertDraft(shipment);

        if (updateShipmentDTO.shipmentCode() != null
                && !updateShipmentDTO.shipmentCode().equals(shipment.getShipmentCode())) {
            verifyCodeUniqueness(updateShipmentDTO.shipmentCode());
            shipment.setShipmentCode(updateShipmentDTO.shipmentCode());
        }

        if (updateShipmentDTO.destinationCompanyId() != null
                && !updateShipmentDTO.destinationCompanyId().equals(shipment.getDestinationCompany().getId())) {

            CompanyEntity destination = findActiveCompanyOrThrow(updateShipmentDTO.destinationCompanyId());

            if (destination.getId().equals(shipment.getOriginCompany().getId())) {
                throw new ApplicationException(ErrorMessage.SHIPMENT_SAME_COMPANY, destination.getId());
            }

            shipment.setDestinationCompany(destination);
        }

        if (updateShipmentDTO.previousCompanyId() != null) {
            shipment.setPreviousCompany(findCompanyOrThrow(updateShipmentDTO.previousCompanyId()));
        }

        if (updateShipmentDTO.notes() != null) {
            shipment.setNotes(updateShipmentDTO.notes());
        }

        ShipmentEntity saved = shipmentRepository.saveAndFlush(shipment);

        audit("SHIPMENT_UPDATED", saved, currentUserService.getCurrentUserId(), Map.of(
                "shipmentCode", saved.getShipmentCode()
        ));

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ShipmentResponseDTO findShipmentById(UUID id) {

        ShipmentEntity shipment = findShipmentEntityById(id);
        assertViewAccess(shipment);

        return toResponse(shipment);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ShipmentResponseDTO> findAllShipments(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<ShipmentEntity> result = shipmentRepository.findAll(allowedShipmentsSpecification(), pageable);

        return toPageResponse(result);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ShipmentResponseDTO> searchShipments(ShipmentSearchParams params) {

        Specification<ShipmentEntity> spec = Specification
                .where(ShipmentSpecifications.hasSearchTerm(params.searchTerm()))
                .and(ShipmentSpecifications.hasStatus(params.status()))
                .and(ShipmentSpecifications.hasOriginCompany(params.originCompanyId()))
                .and(ShipmentSpecifications.hasDestinationCompany(params.destinationCompanyId()));

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(ShipmentSpecifications.belongsToCompany(companyFilter));
        }

        Sort sort = Sort.by(
                params.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC,
                "createdAt"
        );

        Pageable pageable = PageRequest.of(params.page(), params.size(), sort);
        Page<ShipmentEntity> result = shipmentRepository.findAll(spec, pageable);

        return toPageResponse(result);
    }

    @Override
    @Transactional
    public ShipmentResponseDTO addItem(UUID shipmentId, CreateShipmentItemDTO createShipmentItemDTO) {

        ShipmentEntity shipment = findShipmentEntityForUpdate(shipmentId);
        assertOriginAccess(shipment);
        assertDraft(shipment);

        createItem(shipment, createShipmentItemDTO);

        return toResponse(shipment);
    }

    @Override
    @Transactional
    public ShipmentResponseDTO updateItem(UUID shipmentId, UUID itemId,
                                          UpdateShipmentItemDTO updateShipmentItemDTO) {

        ShipmentEntity shipment = findShipmentEntityForUpdate(shipmentId);
        assertOriginAccess(shipment);
        assertDraft(shipment);

        ShipmentItemEntity item = shipmentItemRepository.findByIdAndShipmentId(itemId, shipmentId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.SHIPMENT_ITEM_NOT_FOUND_ID, itemId));

        item.setQuantityDispatched(updateShipmentItemDTO.quantityDispatched());
        shipmentItemRepository.saveAndFlush(item);

        audit("SHIPMENT_ITEM_UPDATED", shipment, currentUserService.getCurrentUserId(), Map.of(
                "shipmentCode", shipment.getShipmentCode(),
                "shipmentItemId", item.getId().toString()
        ));

        return toResponse(shipment);
    }

    @Override
    @Transactional
    public ShipmentResponseDTO removeItem(UUID shipmentId, UUID itemId) {

        ShipmentEntity shipment = findShipmentEntityForUpdate(shipmentId);
        assertOriginAccess(shipment);
        assertDraft(shipment);

        ShipmentItemEntity item = shipmentItemRepository.findByIdAndShipmentId(itemId, shipmentId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.SHIPMENT_ITEM_NOT_FOUND_ID, itemId));

        shipmentItemRepository.delete(item);

        audit("SHIPMENT_ITEM_REMOVED", shipment, currentUserService.getCurrentUserId(), Map.of(
                "shipmentCode", shipment.getShipmentCode(),
                "shipmentItemId", itemId.toString()
        ));

        return toResponse(shipment);
    }

    @Override
    @Transactional
    public ShipmentResponseDTO dispatchShipment(UUID id) {

        ShipmentEntity shipment = findShipmentEntityForUpdate(id);
        assertOriginAccess(shipment);
        assertDraft(shipment);

        List<ShipmentItemEntity> items = shipmentItemRepository.findAllByShipmentId(id);

        if (items.isEmpty()) {
            throw new ApplicationException(ErrorMessage.SHIPMENT_ITEMS_REQUIRED, id);
        }

        UUID currentUserId = currentUserService.getCurrentUserId();
        UserEntity dispatcher = findUserOrThrow(currentUserId);

        for (ShipmentItemEntity item : items) {
            LotEntity lot = item.getLot();

            if (LotStatus.BLOCKED.equals(lot.getStatus()) || LotStatus.RECALLED.equals(lot.getStatus())) {
                throw new ApplicationException(ErrorMessage.LOT_NOT_AVAILABLE, lot.getId());
            }

            BigDecimal available = inventoryService.getAvailableQuantity(
                    shipment.getOriginCompany().getId(), lot.getId());

            if (available.compareTo(item.getQuantityDispatched()) < 0) {
                throw new ApplicationException(ErrorMessage.INSUFFICIENT_STOCK, lot.getId());
            }

            inventoryService.registerDispatchOut(
                    shipment.getOriginCompany(),
                    lot,
                    item.getQuantityDispatched(),
                    shipment.getId(),
                    "Shipment " + shipment.getShipmentCode(),
                    currentUserId
            );
        }

        shipment.setStatus(ShipmentStatus.DISPATCHED);
        shipment.setDispatchedAt(LocalDateTime.now());
        shipment.setDispatchedBy(dispatcher);

        ShipmentEntity saved = shipmentRepository.saveAndFlush(shipment);

        audit("SHIPMENT_DISPATCHED", saved, currentUserId, Map.of(
                "shipmentCode", saved.getShipmentCode()
        ));

        return toResponse(saved);
    }

    @Override
    @Transactional
    public ShipmentResponseDTO cancelShipment(UUID id) {

        ShipmentEntity shipment = findShipmentEntityForUpdate(id);
        assertOriginAccess(shipment);

        if (ShipmentStatus.DISPATCHED.equals(shipment.getStatus())) {
            throw new ApplicationException(ErrorMessage.SHIPMENT_ALREADY_DISPATCHED, id);
        }

        assertDraft(shipment);

        shipment.setStatus(ShipmentStatus.CANCELLED);
        ShipmentEntity saved = shipmentRepository.saveAndFlush(shipment);

        audit("SHIPMENT_CANCELLED", saved, currentUserService.getCurrentUserId(), Map.of(
                "shipmentCode", saved.getShipmentCode()
        ));

        return toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteShipment(UUID id) {

        ShipmentEntity shipment = findShipmentEntityForUpdate(id);
        assertOriginAccess(shipment);
        assertDraft(shipment);

        if (receiptRepository.existsByShipmentId(id)
                || inventoryService.hasMovementsForShipment(id)) {
            throw new ApplicationException(ErrorMessage.SHIPMENT_HAS_RECEIPTS, id);
        }

        shipmentItemRepository.deleteAll(shipmentItemRepository.findAllByShipmentId(id));
        shipmentRepository.delete(shipment);

        auditLogService.record(
                "SHIPMENT_DELETED",
                "SHIPMENT",
                id,
                shipment.getOriginCompany().getId(),
                currentUserService.getCurrentUserId(),
                Map.of("shipmentCode", shipment.getShipmentCode())
        );
    }

    @Override
    public ShipmentEntity findShipmentEntityById(UUID id) {
        return shipmentRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.SHIPMENT_NOT_FOUND_ID, id));
    }

    private ShipmentEntity findShipmentEntityForUpdate(UUID id) {
        return shipmentRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.SHIPMENT_NOT_FOUND_ID, id));
    }

    private void createItem(ShipmentEntity shipment, CreateShipmentItemDTO createShipmentItemDTO) {

        LotEntity lot = lotRepository.findById(createShipmentItemDTO.lotId())
                .orElseThrow(() -> new ApplicationException(
                        ErrorMessage.LOT_NOT_FOUND_ID, createShipmentItemDTO.lotId()));

        if (shipmentItemRepository.existsByShipmentIdAndLotId(shipment.getId(), lot.getId())) {
            throw new ApplicationException(ErrorMessage.SHIPMENT_ITEM_CONFLICT, lot.getId());
        }

        boolean belongsToOrigin = lot.getOriginCompany().getId().equals(shipment.getOriginCompany().getId());
        boolean hasBalance = inventoryBalanceRepository.existsByCompanyIdAndLotId(
                shipment.getOriginCompany().getId(), lot.getId());

        if (!belongsToOrigin && !hasBalance) {
            throw new ApplicationException(ErrorMessage.LOT_NOT_IN_COMPANY_INVENTORY, lot.getId());
        }

        if (LotStatus.BLOCKED.equals(lot.getStatus()) || LotStatus.RECALLED.equals(lot.getStatus())) {
            throw new ApplicationException(ErrorMessage.LOT_NOT_AVAILABLE, lot.getId());
        }

        ShipmentItemEntity item = new ShipmentItemEntity();
        item.setShipment(shipment);
        item.setLot(lot);
        item.setQuantityDispatched(createShipmentItemDTO.quantityDispatched());

        shipmentItemRepository.saveAndFlush(item);
    }

    private Specification<ShipmentEntity> allowedShipmentsSpecification() {

        Specification<ShipmentEntity> spec =
                (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(ShipmentSpecifications.belongsToCompany(companyFilter));
        }

        return spec;
    }

    private PageResponse<ShipmentResponseDTO> toPageResponse(Page<ShipmentEntity> result) {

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

    private ShipmentResponseDTO toResponse(ShipmentEntity shipment) {

        List<ShipmentItemResponseDTO> items = shipmentItemRepository
                .findAllByShipmentId(shipment.getId())
                .stream()
                .map(item -> ShipmentItemResponseDTO.fromEntity(
                        item,
                        receiptItemRepository.sumQuantityReceivedByShipmentItemId(item.getId())
                ))
                .toList();

        return ShipmentResponseDTO.fromEntity(shipment, items);
    }

    private void assertDraft(ShipmentEntity shipment) {
        if (!ShipmentStatus.DRAFT.equals(shipment.getStatus())) {
            throw new ApplicationException(ErrorMessage.SHIPMENT_NOT_DRAFT, shipment.getStatus());
        }
    }

    private void assertOriginAccess(ShipmentEntity shipment) {
        currentUserService.assertCompanyAccess(shipment.getOriginCompany().getId());
    }

    private void assertViewAccess(ShipmentEntity shipment) {

        if (currentUserService.isSuperAdmin()) {
            return;
        }

        UUID companyId = currentUserService.requireCurrentCompanyId();

        boolean visible = shipment.getOriginCompany().getId().equals(companyId)
                || shipment.getDestinationCompany().getId().equals(companyId)
                || (shipment.getPreviousCompany() != null
                && shipment.getPreviousCompany().getId().equals(companyId));

        if (!visible) {
            throw new ApplicationException(ErrorMessage.ACCESS_DENIED, shipment.getId());
        }
    }

    private CompanyEntity findCompanyOrThrow(UUID id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.COMPANY_NOT_FOUND_ID, id));
    }

    private CompanyEntity findActiveCompanyOrThrow(UUID id) {

        CompanyEntity company = findCompanyOrThrow(id);

        if (!CompanyStatus.ACTIVE.equals(company.getStatus())) {
            throw new ApplicationException(ErrorMessage.COMPANY_INACTIVE, id);
        }

        return company;
    }

    private UserEntity findCurrentUser() {
        return findUserOrThrow(currentUserService.getCurrentUserId());
    }

    private UserEntity findUserOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.USER_NOT_FOUND_ID, id));
    }

    private void verifyCodeUniqueness(String shipmentCode) {
        shipmentRepository.findByShipmentCode(shipmentCode).ifPresent(existing -> {
            throw new ApplicationException(ErrorMessage.SHIPMENT_CODE_CONFLICT, shipmentCode);
        });
    }

    private String resolveCode(String requestedCode) {

        if (requestedCode != null && !requestedCode.isBlank()) {
            verifyCodeUniqueness(requestedCode);
            return requestedCode;
        }

        for (int attempt = 0; attempt < 5; attempt++) {
            String generated = "SHP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            if (shipmentRepository.findByShipmentCode(generated).isEmpty()) {
                return generated;
            }
        }

        throw new ApplicationException(ErrorMessage.SHIPMENT_CODE_CONFLICT, "generated");
    }

    private void audit(String action, ShipmentEntity shipment, UUID userId, Map<String, Object> details) {
        auditLogService.record(
                action,
                "SHIPMENT",
                shipment.getId(),
                shipment.getOriginCompany() != null ? shipment.getOriginCompany().getId() : null,
                userId,
                details
        );
    }
}
