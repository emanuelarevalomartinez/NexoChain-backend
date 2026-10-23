package com.nexo_chain.modules.receipts.service;

import com.nexo_chain.modules.audit_logs.service.AuditLogService;
import com.nexo_chain.modules.incidents.enums.IncidentSeverity;
import com.nexo_chain.modules.incidents.enums.IncidentType;
import com.nexo_chain.modules.incidents.service.IncidentService;
import com.nexo_chain.modules.inventory.service.InventoryService;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.receipt_items.entity.ReceiptItemEntity;
import com.nexo_chain.modules.receipt_items.repository.ReceiptItemRepository;
import com.nexo_chain.modules.receipts.dto.CreateReceiptDTO;
import com.nexo_chain.modules.receipts.dto.CreateReceiptItemDTO;
import com.nexo_chain.modules.receipts.dto.ReceiptItemResponseDTO;
import com.nexo_chain.modules.receipts.dto.ReceiptResponseDTO;
import com.nexo_chain.modules.receipts.dto.ReceiptSearchParams;
import com.nexo_chain.modules.receipts.entity.ReceiptEntity;
import com.nexo_chain.modules.receipts.repository.ReceiptRepository;
import com.nexo_chain.modules.receipts.repository.specifications.ReceiptSpecifications;
import com.nexo_chain.modules.shipment_items.entity.ShipmentItemEntity;
import com.nexo_chain.modules.shipment_items.repository.ShipmentItemRepository;
import com.nexo_chain.modules.shipments.entity.ShipmentEntity;
import com.nexo_chain.modules.shipments.enums.ShipmentStatus;
import com.nexo_chain.modules.shipments.repository.ShipmentRepository;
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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@AllArgsConstructor
public class ReceiptServiceImpl implements ReceiptService {

    private final ReceiptRepository receiptRepository;
    private final ReceiptItemRepository receiptItemRepository;
    private final ShipmentRepository shipmentRepository;
    private final ShipmentItemRepository shipmentItemRepository;
    private final UserRepository userRepository;
    private final InventoryService inventoryService;
    private final IncidentService incidentService;
    private final CurrentUserService currentUserService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public ReceiptResponseDTO createReceipt(CreateReceiptDTO createReceiptDTO) {

        ShipmentEntity shipment = findShipmentForUpdate(createReceiptDTO.shipmentId());
        assertDestinationAccess(shipment);

        if (!ShipmentStatus.DISPATCHED.equals(shipment.getStatus())
                && !ShipmentStatus.PARTIALLY_RECEIVED.equals(shipment.getStatus())) {
            throw new ApplicationException(ErrorMessage.RECEIPT_SHIPMENT_NOT_DISPATCHED, shipment.getStatus());
        }

        boolean finalReceipt = createReceiptDTO.finalReceipt() == null
                || createReceiptDTO.finalReceipt();

        if (finalReceipt && receiptRepository.existsByShipmentIdAndFinalReceiptTrue(shipment.getId())) {
            throw new ApplicationException(ErrorMessage.RECEIPT_ALREADY_FINAL, shipment.getId());
        }

        if (createReceiptDTO.items() == null || createReceiptDTO.items().isEmpty()) {
            throw new ApplicationException(ErrorMessage.RECEIPT_ITEMS_REQUIRED, shipment.getId());
        }

        UUID currentUserId = currentUserService.getCurrentUserId();
        UserEntity receiver = findUserOrThrow(currentUserId);

        ReceiptEntity receipt = new ReceiptEntity();
        receipt.setReceiptCode(resolveCode(createReceiptDTO.receiptCode()));
        receipt.setShipment(shipment);
        receipt.setReceivedBy(receiver);
        receipt.setFinalReceipt(finalReceipt);
        receipt.setNotes(createReceiptDTO.notes());
        receipt.setReceivedAt(createReceiptDTO.receivedAt() != null
                ? createReceiptDTO.receivedAt() : LocalDateTime.now());

        ReceiptEntity savedReceipt = receiptRepository.saveAndFlush(receipt);

        Set<UUID> seenItems = new HashSet<>();

        for (CreateReceiptItemDTO itemDTO : createReceiptDTO.items()) {

            if (!seenItems.add(itemDTO.shipmentItemId())) {
                throw new ApplicationException(ErrorMessage.RECEIPT_ITEM_DUPLICATED, itemDTO.shipmentItemId());
            }

            ShipmentItemEntity shipmentItem = shipmentItemRepository
                    .findByIdAndShipmentId(itemDTO.shipmentItemId(), shipment.getId())
                    .orElseThrow(() -> new ApplicationException(
                            ErrorMessage.RECEIPT_ITEM_NOT_IN_SHIPMENT, itemDTO.shipmentItemId()));

            BigDecimal alreadyReceived = receiptItemRepository
                    .sumQuantityReceivedByShipmentItemId(shipmentItem.getId());

            BigDecimal newTotal = alreadyReceived.add(itemDTO.quantityReceived());

            if (newTotal.compareTo(shipmentItem.getQuantityDispatched()) > 0) {
                throw new ApplicationException(
                        ErrorMessage.RECEIPT_QUANTITY_EXCEEDS_DISPATCHED, shipmentItem.getId());
            }

            ReceiptItemEntity receiptItem = new ReceiptItemEntity();
            receiptItem.setReceipt(savedReceipt);
            receiptItem.setShipment(shipment);
            receiptItem.setShipmentItem(shipmentItem);
            receiptItem.setQuantityReceived(itemDTO.quantityReceived());
            receiptItem.setNotes(itemDTO.notes());
            receiptItemRepository.save(receiptItem);

            if (itemDTO.quantityReceived().signum() > 0) {
                LotEntity lot = shipmentItem.getLot();
                inventoryService.registerReceiptIn(
                        shipment.getDestinationCompany(),
                        lot,
                        itemDTO.quantityReceived(),
                        savedReceipt.getId(),
                        "Receipt " + savedReceipt.getReceiptCode(),
                        currentUserId
                );
            }
        }

        receiptItemRepository.flush();

        List<ReceiptItemEntity> receiptItems = receiptItemRepository.findAllByReceiptId(savedReceipt.getId());
        List<String> shortfalls = finalReceipt
                ? calculateShortfalls(shipment.getId(), receiptItems)
                : List.of();

        if (finalReceipt) {
            shipment.setStatus(shortfalls.isEmpty() ? ShipmentStatus.RECEIVED : ShipmentStatus.DISCREPANCY);
        } else {
            shipment.setStatus(ShipmentStatus.PARTIALLY_RECEIVED);
        }

        shipmentRepository.saveAndFlush(shipment);

        if (finalReceipt && !shortfalls.isEmpty()) {
            incidentService.createAutomaticIncident(
                    shipment.getDestinationCompany(),
                    null,
                    shipment,
                    savedReceipt,
                    IncidentType.QUANTITY_DISCREPANCY,
                    IncidentSeverity.HIGH,
                    "Final receipt " + savedReceipt.getReceiptCode()
                            + " has quantity discrepancies: " + String.join("; ", shortfalls),
                    currentUserId
            );
        }

        auditLogService.record(
                "RECEIPT_CREATED",
                "RECEIPT",
                savedReceipt.getId(),
                shipment.getDestinationCompany().getId(),
                currentUserId,
                Map.of(
                        "receiptCode", savedReceipt.getReceiptCode(),
                        "shipmentCode", shipment.getShipmentCode(),
                        "finalReceipt", finalReceipt
                )
        );

        return toResponse(savedReceipt);
    }

    @Override
    @Transactional(readOnly = true)
    public ReceiptResponseDTO findReceiptById(UUID id) {

        ReceiptEntity receipt = findReceiptOrThrow(id);
        assertViewAccess(receipt.getShipment());

        return toResponse(receipt);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReceiptResponseDTO> findReceiptsByShipment(UUID shipmentId) {

        ShipmentEntity shipment = findShipmentOrThrow(shipmentId);
        assertViewAccess(shipment);

        return receiptRepository.findAllByShipmentIdOrderByReceivedAtDesc(shipmentId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReceiptItemResponseDTO> findItemsByReceipt(UUID receiptId) {

        ReceiptEntity receipt = findReceiptOrThrow(receiptId);
        assertViewAccess(receipt.getShipment());

        return receiptItemRepository.findAllByReceiptId(receiptId)
                .stream()
                .map(ReceiptItemResponseDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReceiptResponseDTO> findAllReceipts(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("receivedAt").descending());
        Page<ReceiptEntity> result = receiptRepository.findAll(allowedReceiptsSpecification(), pageable);

        return toPageResponse(result);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReceiptResponseDTO> searchReceipts(ReceiptSearchParams params) {

        Specification<ReceiptEntity> spec = Specification
                .where(ReceiptSpecifications.hasSearchTerm(params.searchTerm()))
                .and(ReceiptSpecifications.hasShipment(params.shipmentId()))
                .and(ReceiptSpecifications.hasFinalReceipt(params.finalReceipt()));

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(ReceiptSpecifications.belongsToCompany(companyFilter));
        }

        Sort sort = Sort.by(
                params.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC,
                "receivedAt"
        );

        Pageable pageable = PageRequest.of(params.page(), params.size(), sort);
        Page<ReceiptEntity> result = receiptRepository.findAll(spec, pageable);

        return toPageResponse(result);
    }

    private List<String> calculateShortfalls(UUID shipmentId, List<ReceiptItemEntity> currentItems) {

        List<String> shortfalls = new ArrayList<>();

        for (ShipmentItemEntity item : shipmentItemRepository.findAllByShipmentId(shipmentId)) {

            BigDecimal received = receiptItemRepository
                    .sumQuantityReceivedByShipmentItemId(item.getId());

            BigDecimal pending = item.getQuantityDispatched().subtract(received);

            if (pending.signum() > 0) {
                shortfalls.add(item.getLot().getLotCode() + " pending " + pending.toPlainString());
            }
        }

        return shortfalls;
    }

    private Specification<ReceiptEntity> allowedReceiptsSpecification() {

        Specification<ReceiptEntity> spec =
                (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(ReceiptSpecifications.belongsToCompany(companyFilter));
        }

        return spec;
    }

    private PageResponse<ReceiptResponseDTO> toPageResponse(Page<ReceiptEntity> result) {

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

    private ReceiptResponseDTO toResponse(ReceiptEntity receipt) {

        List<ReceiptItemResponseDTO> items = receiptItemRepository
                .findAllByReceiptId(receipt.getId())
                .stream()
                .map(ReceiptItemResponseDTO::fromEntity)
                .toList();

        return ReceiptResponseDTO.fromEntity(receipt, items);
    }

    private void assertDestinationAccess(ShipmentEntity shipment) {

        if (currentUserService.isSuperAdmin()) {
            return;
        }

        UUID companyId = currentUserService.requireCurrentCompanyId();

        if (!shipment.getDestinationCompany().getId().equals(companyId)) {
            throw new ApplicationException(ErrorMessage.ACCESS_DENIED, shipment.getId());
        }
    }

    private void assertViewAccess(ShipmentEntity shipment) {

        if (currentUserService.isSuperAdmin()) {
            return;
        }

        UUID companyId = currentUserService.requireCurrentCompanyId();

        boolean visible = shipment.getOriginCompany().getId().equals(companyId)
                || shipment.getDestinationCompany().getId().equals(companyId);

        if (!visible) {
            throw new ApplicationException(ErrorMessage.ACCESS_DENIED, shipment.getId());
        }
    }

    private ShipmentEntity findShipmentOrThrow(UUID id) {
        return shipmentRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.SHIPMENT_NOT_FOUND_ID, id));
    }

    private ShipmentEntity findShipmentForUpdate(UUID id) {
        return shipmentRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.SHIPMENT_NOT_FOUND_ID, id));
    }

    private ReceiptEntity findReceiptOrThrow(UUID id) {
        return receiptRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.RECEIPT_NOT_FOUND_ID, id));
    }

    private UserEntity findUserOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.USER_NOT_FOUND_ID, id));
    }

    private String resolveCode(String requestedCode) {

        if (requestedCode != null && !requestedCode.isBlank()) {
            receiptRepository.findByReceiptCode(requestedCode).ifPresent(existing -> {
                throw new ApplicationException(ErrorMessage.RECEIPT_CODE_CONFLICT, requestedCode);
            });
            return requestedCode;
        }

        for (int attempt = 0; attempt < 5; attempt++) {
            String generated = "RCP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            if (receiptRepository.findByReceiptCode(generated).isEmpty()) {
                return generated;
            }
        }

        throw new ApplicationException(ErrorMessage.RECEIPT_CODE_CONFLICT, "generated");
    }
}
