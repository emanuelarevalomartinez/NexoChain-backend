package com.nexo_chain.modules.traceability.service;

import com.nexo_chain.modules.box_lots.entity.BoxLotEntity;
import com.nexo_chain.modules.box_lots.repository.BoxLotRepository;
import com.nexo_chain.modules.boxes.entity.BoxEntity;
import com.nexo_chain.modules.boxes.repository.BoxRepository;
import com.nexo_chain.modules.incidents.entity.IncidentEntity;
import com.nexo_chain.modules.incidents.repository.IncidentRepository;
import com.nexo_chain.modules.inventory.entity.InventoryBalanceEntity;
import com.nexo_chain.modules.inventory.entity.InventoryMovementEntity;
import com.nexo_chain.modules.inventory.enums.InventoryMovementType;
import com.nexo_chain.modules.inventory.repository.InventoryBalanceRepository;
import com.nexo_chain.modules.inventory.repository.InventoryMovementRepository;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.lot_status_changes.entity.LotStatusChangeEntity;
import com.nexo_chain.modules.lots.lot_status_changes.repository.LotStatusChangeRepository;
import com.nexo_chain.modules.lots.repository.LotRepository;
import com.nexo_chain.modules.pallet_boxes.entity.PalletBoxEntity;
import com.nexo_chain.modules.pallet_boxes.repository.PalletBoxRepository;
import com.nexo_chain.modules.pallets.entity.PalletEntity;
import com.nexo_chain.modules.pallets.repository.PalletRepository;
import com.nexo_chain.modules.receipt_items.entity.ReceiptItemEntity;
import com.nexo_chain.modules.receipt_items.repository.ReceiptItemRepository;
import com.nexo_chain.modules.shipment_items.entity.ShipmentItemEntity;
import com.nexo_chain.modules.shipment_items.repository.ShipmentItemRepository;
import com.nexo_chain.modules.shipments.entity.ShipmentEntity;
import com.nexo_chain.modules.shipments.enums.ShipmentStatus;
import com.nexo_chain.modules.traceability.dto.BoxTraceabilityResponse;
import com.nexo_chain.modules.traceability.dto.PalletTraceabilityResponse;
import com.nexo_chain.modules.traceability.dto.QrTraceabilityResponse;
import com.nexo_chain.modules.traceability.dto.TraceabilityResponse;
import com.nexo_chain.modules.traceability.dto.TraceabilityResponse.BoxInfo;
import com.nexo_chain.modules.traceability.dto.TraceabilityResponse.IncidentEvent;
import com.nexo_chain.modules.traceability.dto.TraceabilityResponse.InventoryPosition;
import com.nexo_chain.modules.traceability.dto.TraceabilityResponse.MovementEvent;
import com.nexo_chain.modules.traceability.dto.TraceabilityResponse.PalletInfo;
import com.nexo_chain.modules.traceability.dto.TraceabilityResponse.ReceiptEvent;
import com.nexo_chain.modules.traceability.dto.TraceabilityResponse.ShipmentEvent;
import com.nexo_chain.modules.traceability.dto.TraceabilityResponse.StatusChangeEvent;
import com.nexo_chain.modules.traceability.dto.TraceabilityResponse.TimelineEvent;
import com.nexo_chain.modules.traceability.dto.TraceabilityResponse.TransformationEvent;
import com.nexo_chain.modules.transformation_inputs.entity.TransformationInputEntity;
import com.nexo_chain.modules.transformation_inputs.repository.TransformationInputRepository;
import com.nexo_chain.modules.transformation_outputs.entity.TransformationOutputEntity;
import com.nexo_chain.modules.transformation_outputs.repository.TransformationOutputRepository;
import com.nexo_chain.modules.transformations.enums.TransformationStatus;
import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import com.nexo_chain.shared.files.ImageFolder;
import com.nexo_chain.shared.files.ImageUrlResolver;
import com.nexo_chain.shared.security.CurrentUserService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@AllArgsConstructor
public class TraceabilityServiceImpl implements TraceabilityService {

    private final LotRepository lotRepository;
    private final BoxRepository boxRepository;
    private final PalletRepository palletRepository;
    private final InventoryBalanceRepository inventoryBalanceRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final LotStatusChangeRepository lotStatusChangeRepository;
    private final ShipmentItemRepository shipmentItemRepository;
    private final ReceiptItemRepository receiptItemRepository;
    private final TransformationInputRepository transformationInputRepository;
    private final TransformationOutputRepository transformationOutputRepository;
    private final IncidentRepository incidentRepository;
    private final BoxLotRepository boxLotRepository;
    private final PalletBoxRepository palletBoxRepository;
    private final CurrentUserService currentUserService;

    @Override
    @Transactional(readOnly = true)
    public TraceabilityResponse getLotTraceability(UUID lotId) {

        LotEntity lot = findLotOrThrow(lotId);
        assertLotVisibility(lot);

        return buildLotTraceability(lot);
    }

    @Override
    @Transactional(readOnly = true)
    public BoxTraceabilityResponse getBoxTraceability(UUID boxId) {

        BoxEntity box = findBoxOrThrow(boxId);
        currentUserService.assertCompanyAccess(box.getCompany().getId());

        return buildBoxTraceability(box);
    }

    @Override
    @Transactional(readOnly = true)
    public PalletTraceabilityResponse getPalletTraceability(UUID palletId) {

        PalletEntity pallet = findPalletOrThrow(palletId);
        currentUserService.assertCompanyAccess(pallet.getCompany().getId());

        return buildPalletTraceability(pallet);
    }

    @Override
    @Transactional(readOnly = true)
    public QrTraceabilityResponse resolveQr(UUID qrToken) {

        Optional<LotEntity> lot = lotRepository.findByQrToken(qrToken);

        if (lot.isPresent()) {
            assertLotVisibility(lot.get());
            return new QrTraceabilityResponse(
                    "LOT",
                    lot.get().getId(),
                    lot.get().getLotCode(),
                    qrToken,
                    buildLotTraceability(lot.get()),
                    null,
                    null
            );
        }

        Optional<BoxEntity> box = boxRepository.findByQrToken(qrToken);

        if (box.isPresent()) {
            currentUserService.assertCompanyAccess(box.get().getCompany().getId());
            return new QrTraceabilityResponse(
                    "BOX",
                    box.get().getId(),
                    box.get().getBoxCode(),
                    qrToken,
                    null,
                    buildBoxTraceability(box.get()),
                    null
            );
        }

        Optional<PalletEntity> pallet = palletRepository.findByQrToken(qrToken);

        if (pallet.isPresent()) {
            currentUserService.assertCompanyAccess(pallet.get().getCompany().getId());
            return new QrTraceabilityResponse(
                    "PALLET",
                    pallet.get().getId(),
                    pallet.get().getPalletCode(),
                    qrToken,
                    null,
                    null,
                    buildPalletTraceability(pallet.get())
            );
        }

        throw new ApplicationException(ErrorMessage.QR_TOKEN_NOT_FOUND, qrToken);
    }

    private TraceabilityResponse buildLotTraceability(LotEntity lot) {

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        List<InventoryBalanceEntity> balances = companyFilter == null
                ? inventoryBalanceRepository.findAllByLotId(lot.getId())
                : inventoryBalanceRepository.findAllByLotIdAndCompanyId(lot.getId(), companyFilter);

        List<InventoryMovementEntity> movements = companyFilter == null
                ? inventoryMovementRepository.findAllByLotIdOrderByCreatedAtAsc(lot.getId())
                : inventoryMovementRepository.findAllByLotIdAndCompanyIdOrderByCreatedAtAsc(
                        lot.getId(), companyFilter);

        List<LotStatusChangeEntity> statusChanges =
                lotStatusChangeRepository.findAllByLotIdOrderByChangedAtDesc(lot.getId());

        List<ShipmentItemEntity> shipmentItems = shipmentItemRepository.findAllByLotId(lot.getId())
                .stream()
                .filter(item -> isShipmentVisible(item.getShipment(), companyFilter))
                .filter(item -> isShipmentHistorical(item.getShipment()))
                .toList();

        List<ReceiptItemEntity> receiptItems = receiptItemRepository
                .findAllByShipmentItem_Lot_Id(lot.getId())
                .stream()
                .filter(item -> isShipmentVisible(item.getShipment(), companyFilter))
                .toList();

        List<TransformationInputEntity> directInputs =
                transformationInputRepository.findAllByLotId(lot.getId());

        List<TransformationOutputEntity> directOutputs =
                transformationOutputRepository.findAllByLotId(lot.getId());

        Set<UUID> transformationIds = new HashSet<>();

        directInputs.forEach(input -> transformationIds.add(input.getTransformation().getId()));
        directOutputs.forEach(output -> transformationIds.add(output.getTransformation().getId()));

        List<TransformationInputEntity> transformationInputs = transformationIds.isEmpty()
                ? List.of()
                : transformationInputRepository.findAllByTransformationIdIn(transformationIds)
                        .stream()
                        .filter(input -> isTransformationVisible(
                                input.getTransformation().getCompany().getId(), companyFilter))
                        .toList();

        List<TransformationOutputEntity> transformationOutputs = transformationIds.isEmpty()
                ? List.of()
                : transformationOutputRepository.findAllByTransformationIdIn(transformationIds)
                        .stream()
                        .filter(output -> isTransformationVisible(
                                output.getTransformation().getCompany().getId(), companyFilter))
                        .toList();

        List<IncidentEntity> incidents = incidentRepository.findAllByLotIdOrderByCreatedAtDesc(lot.getId())
                .stream()
                .filter(incident -> isCompanyVisible(incident.getCompany().getId(), companyFilter))
                .toList();

        List<BoxLotEntity> boxLots = boxLotRepository.findAllByLotId(lot.getId())
                .stream()
                .filter(boxLot -> isCompanyVisible(boxLot.getBox().getCompany().getId(), companyFilter))
                .toList();

        List<InventoryPosition> inventory = balances.stream()
                .map(this::toInventoryPosition)
                .toList();

        List<MovementEvent> movementEvents = movements.stream()
                .map(this::toMovementEvent)
                .toList();

        List<StatusChangeEvent> statusChangeEvents = statusChanges.stream()
                .map(this::toStatusChangeEvent)
                .toList();

        Map<UUID, BigDecimal> receivedByShipmentItem = new LinkedHashMap<>();

        for (ReceiptItemEntity receiptItem : receiptItems) {
            receivedByShipmentItem.merge(
                    receiptItem.getShipmentItem().getId(),
                    receiptItem.getQuantityReceived(),
                    BigDecimal::add
            );
        }

        List<ShipmentEvent> shipmentEvents = shipmentItems.stream()
                .map(item -> toShipmentEvent(item, receivedByShipmentItem.getOrDefault(item.getId(), BigDecimal.ZERO)))
                .toList();

        List<ReceiptEvent> receiptEvents = receiptItems.stream()
                .map(this::toReceiptEvent)
                .toList();

        List<TransformationEvent> transformationEvents = new ArrayList<>();

        for (TransformationInputEntity input : transformationInputs) {
            transformationEvents.add(toTransformationEvent(input));
        }

        for (TransformationOutputEntity output : transformationOutputs) {
            transformationEvents.add(toTransformationEvent(output));
        }

        List<IncidentEvent> incidentEvents = incidents.stream()
                .map(this::toIncidentEvent)
                .toList();

        List<BoxInfo> boxInfos = boxLots.stream()
                .map(this::toBoxInfo)
                .toList();

        List<PalletInfo> palletInfos = buildPalletInfosFromBoxes(boxInfos);

        List<TimelineEvent> timeline = buildTimeline(
                lot,
                movements,
                statusChanges,
                shipmentEvents,
                receiptEvents,
                transformationEvents,
                incidentEvents
        );

        String imageUrl = ImageUrlResolver.resolve(ImageFolder.LOTS, lot.getId(), lot.getImageFileName());

        return new TraceabilityResponse(
                lot.getId(),
                lot.getLotCode(),
                lot.getQrToken(),
                lot.getProduct() != null ? lot.getProduct().getId() : null,
                lot.getProduct() != null ? lot.getProduct().getName() : null,
                lot.getProduct() != null ? lot.getProduct().getSku() : null,
                lot.getOriginCompany() != null ? lot.getOriginCompany().getId() : null,
                lot.getOriginCompany() != null ? lot.getOriginCompany().getName() : null,
                lot.getPreviousCompany() != null ? lot.getPreviousCompany().getId() : null,
                lot.getPreviousCompany() != null ? lot.getPreviousCompany().getName() : null,
                lot.getStatus(),
                lot.getQuality(),
                lot.getInitialQuantity(),
                lot.getManufactureDate(),
                lot.getExpirationDate(),
                imageUrl,
                lot.getCreatedAt(),
                inventory,
                movementEvents,
                statusChangeEvents,
                shipmentEvents,
                receiptEvents,
                transformationEvents,
                incidentEvents,
                boxInfos,
                palletInfos,
                timeline
        );
    }

    private BoxTraceabilityResponse buildBoxTraceability(BoxEntity box) {

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        List<BoxLotEntity> boxLots = boxLotRepository.findAllByBoxId(box.getId());

        List<TraceabilityResponse> lots = boxLots.stream()
                .map(BoxLotEntity::getLot)
                .filter(this::isLotVisible)
                .map(this::buildLotTraceability)
                .toList();

        PalletBoxEntity palletBox = palletBoxRepository.findByBoxId(box.getId()).orElse(null);
        PalletInfo palletInfo = palletBox != null
                ? buildPalletInfo(palletBox.getPallet(), companyFilter)
                : null;

        return new BoxTraceabilityResponse(
                box.getId(),
                box.getBoxCode(),
                box.getStatus(),
                box.getQrToken(),
                box.getCompany() != null ? box.getCompany().getId() : null,
                box.getCompany() != null ? box.getCompany().getName() : null,
                palletInfo,
                lots,
                box.getCreatedAt(),
                box.getUpdatedAt()
        );
    }

    private PalletTraceabilityResponse buildPalletTraceability(PalletEntity pallet) {

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        List<BoxTraceabilityResponse> boxes = palletBoxRepository.findAllByPalletId(pallet.getId())
                .stream()
                .map(PalletBoxEntity::getBox)
                .filter(box -> isCompanyVisible(box.getCompany().getId(), companyFilter))
                .map(this::buildBoxTraceability)
                .toList();

        return new PalletTraceabilityResponse(
                pallet.getId(),
                pallet.getPalletCode(),
                pallet.getStatus(),
                pallet.getQrToken(),
                pallet.getCompany() != null ? pallet.getCompany().getId() : null,
                pallet.getCompany() != null ? pallet.getCompany().getName() : null,
                boxes,
                pallet.getCreatedAt(),
                pallet.getUpdatedAt()
        );
    }

    private PalletInfo buildPalletInfo(PalletEntity pallet, UUID companyFilter) {

        List<BoxInfo> boxes = palletBoxRepository.findAllByPalletId(pallet.getId())
                .stream()
                .map(PalletBoxEntity::getBox)
                .filter(box -> isCompanyVisible(box.getCompany().getId(), companyFilter))
                .map(box -> new BoxInfo(
                        box.getId(),
                        box.getBoxCode(),
                        box.getStatus(),
                        pallet.getId(),
                        pallet.getPalletCode(),
                        null
                ))
                .toList();

        return new PalletInfo(
                pallet.getId(),
                pallet.getPalletCode(),
                pallet.getStatus(),
                boxes
        );
    }

    private List<PalletInfo> buildPalletInfosFromBoxes(List<BoxInfo> boxInfos) {

        Map<UUID, List<BoxInfo>> grouped = new LinkedHashMap<>();
        Map<UUID, PalletEntity> pallets = new LinkedHashMap<>();

        for (BoxInfo boxInfo : boxInfos) {
            if (boxInfo.palletId() == null) {
                continue;
            }

            grouped.computeIfAbsent(boxInfo.palletId(), key -> new ArrayList<>()).add(boxInfo);

            if (!pallets.containsKey(boxInfo.palletId())) {
                palletRepository.findById(boxInfo.palletId()).ifPresent(pallet -> pallets.put(pallet.getId(), pallet));
            }
        }

        List<PalletInfo> result = new ArrayList<>();

        for (Map.Entry<UUID, List<BoxInfo>> entry : grouped.entrySet()) {
            PalletEntity pallet = pallets.get(entry.getKey());

            if (pallet != null) {
                result.add(new PalletInfo(
                        pallet.getId(),
                        pallet.getPalletCode(),
                        pallet.getStatus(),
                        entry.getValue()
                ));
            }
        }

        return result;
    }

    private List<TimelineEvent> buildTimeline(
            LotEntity lot,
            List<InventoryMovementEntity> movements,
            List<LotStatusChangeEntity> statusChanges,
            List<ShipmentEvent> shipmentEvents,
            List<ReceiptEvent> receiptEvents,
            List<TransformationEvent> transformationEvents,
            List<IncidentEvent> incidentEvents
    ) {

        List<TimelineEvent> timeline = new ArrayList<>();

        for (InventoryMovementEntity movement : movements) {
            if (InventoryMovementType.LOT_CREATED.equals(movement.getMovementType())) {
                timeline.add(new TimelineEvent(
                        movement.getCreatedAt(),
                        "LOT_CREATED",
                        "Lot created",
                        "Initial quantity " + movement.getQuantity().toPlainString()
                                + " registered for " + movement.getCompany().getName(),
                        movement.getId(),
                        Map.of(
                                "quantity", movement.getQuantity(),
                                "companyId", movement.getCompany().getId(),
                                "companyName", movement.getCompany().getName()
                        )
                ));
            } else if (InventoryMovementType.ADJUSTMENT.equals(movement.getMovementType())) {
                timeline.add(new TimelineEvent(
                        movement.getCreatedAt(),
                        "INVENTORY_ADJUSTMENT",
                        "Inventory adjustment",
                        signedQuantity(movement.getQuantity()) + " adjusted for "
                                + movement.getCompany().getName()
                                + (movement.getNotes() != null ? ": " + movement.getNotes() : ""),
                        movement.getId(),
                        Map.of(
                                "quantity", movement.getQuantity(),
                                "companyId", movement.getCompany().getId(),
                                "companyName", movement.getCompany().getName()
                        )
                ));
            }
        }

        for (LotStatusChangeEntity change : statusChanges) {
            Map<String, Object> details = new LinkedHashMap<>();
            details.put("fromStatus", change.getFromStatus().name());
            details.put("toStatus", change.getToStatus().name());
            details.put("reason", change.getReason());

            timeline.add(new TimelineEvent(
                    change.getChangedAt(),
                    "STATUS_CHANGED",
                    "Status changed to " + change.getToStatus().name(),
                    change.getFromStatus().name() + " -> " + change.getToStatus().name()
                            + ". " + (change.getReason() != null ? change.getReason() : "No reason supplied"),
                    change.getId(),
                    details
            ));
        }

        for (ShipmentEvent shipment : shipmentEvents) {
            LocalDateTime occurredAt = shipment.dispatchedAt() != null
                    ? shipment.dispatchedAt() : shipment.createdAt();

            timeline.add(new TimelineEvent(
                    occurredAt,
                    "SHIPMENT_DISPATCHED",
                    "Shipment dispatched",
                    shipment.quantityDispatched().toPlainString() + " units from "
                            + shipment.originCompanyName() + " to " + shipment.destinationCompanyName(),
                    shipment.shipmentId(),
                    Map.of(
                            "shipmentCode", shipment.shipmentCode(),
                            "quantityDispatched", shipment.quantityDispatched(),
                            "quantityReceived", shipment.quantityReceived(),
                            "quantityPending", shipment.quantityPending()
                    )
            ));
        }

        for (ReceiptEvent receipt : receiptEvents) {
            timeline.add(new TimelineEvent(
                    receipt.receivedAt(),
                    "SHIPMENT_RECEIVED",
                    "Shipment received",
                    receipt.quantityReceived().toPlainString() + " units received in receipt "
                            + receipt.receiptCode(),
                    receipt.receiptId(),
                    Map.of(
                            "receiptCode", receipt.receiptCode(),
                            "shipmentCode", receipt.shipmentCode(),
                            "quantityReceived", receipt.quantityReceived()
                    )
            ));
        }

        for (TransformationEvent transformation : transformationEvents) {
            String title = "INPUT".equals(transformation.role())
                    ? "Transformation input consumed"
                    : "Transformation output produced";

            if (TransformationStatus.CANCELLED.equals(transformation.status())) {
                title += " (cancelled)";
            }

            timeline.add(new TimelineEvent(
                    transformation.performedAt(),
                    "TRANSFORMATION_" + transformation.role(),
                    title,
                    transformation.quantity().toPlainString() + " units of "
                            + transformation.lotCode() + " in transformation "
                            + transformation.transformationCode(),
                    transformation.transformationId(),
                    Map.of(
                            "transformationCode", transformation.transformationCode(),
                            "role", transformation.role(),
                            "quantity", transformation.quantity()
                    )
            ));
        }

        for (IncidentEvent incident : incidentEvents) {
            timeline.add(new TimelineEvent(
                    incident.createdAt(),
                    "INCIDENT",
                    "Incident " + incident.incidentCode(),
                    incident.incidentType().name() + " (" + incident.severity().name() + "): "
                            + incident.description(),
                    incident.id(),
                    Map.of(
                            "incidentCode", incident.incidentCode(),
                            "status", incident.status().name(),
                            "severity", incident.severity().name()
                    )
            ));
        }

        if (timeline.isEmpty()) {
            timeline.add(new TimelineEvent(
                    lot.getCreatedAt(),
                    "LOT_CREATED",
                    "Lot created",
                    "Lot " + lot.getLotCode() + " created",
                    lot.getId(),
                    Map.of("lotCode", lot.getLotCode())
            ));
        }

        return timeline.stream()
                .sorted(Comparator.comparing(
                        TimelineEvent::occurredAt,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ))
                .toList();
    }

    private InventoryPosition toInventoryPosition(InventoryBalanceEntity balance) {

        return new InventoryPosition(
                balance.getCompany() != null ? balance.getCompany().getId() : null,
                balance.getCompany() != null ? balance.getCompany().getName() : null,
                balance.getQuantityAvailable(),
                balance.getUpdatedAt()
        );
    }

    private MovementEvent toMovementEvent(InventoryMovementEntity movement) {

        return new MovementEvent(
                movement.getId(),
                movement.getMovementType(),
                movement.getQuantity(),
                movement.getCompany() != null ? movement.getCompany().getId() : null,
                movement.getCompany() != null ? movement.getCompany().getName() : null,
                movement.getShipmentId(),
                movement.getReceiptId(),
                movement.getTransformationId(),
                movement.getNotes(),
                movement.getCreatedAt()
        );
    }

    private StatusChangeEvent toStatusChangeEvent(LotStatusChangeEntity change) {

        return new StatusChangeEvent(
                change.getId(),
                change.getFromStatus(),
                change.getToStatus(),
                change.getReason(),
                change.getChangedBy() != null ? change.getChangedBy().getId() : null,
                change.getChangedBy() != null ? change.getChangedBy().getFullName() : null,
                change.getChangedAt()
        );
    }

    private ShipmentEvent toShipmentEvent(ShipmentItemEntity item, BigDecimal received) {

        ShipmentEntity shipment = item.getShipment();

        return new ShipmentEvent(
                item.getId(),
                shipment.getId(),
                shipment.getShipmentCode(),
                shipment.getStatus(),
                shipment.getOriginCompany().getId(),
                shipment.getOriginCompany().getName(),
                shipment.getDestinationCompany().getId(),
                shipment.getDestinationCompany().getName(),
                item.getQuantityDispatched(),
                received,
                item.getQuantityDispatched().subtract(received),
                shipment.getDispatchedAt(),
                shipment.getCreatedAt()
        );
    }

    private ReceiptEvent toReceiptEvent(ReceiptItemEntity item) {

        return new ReceiptEvent(
                item.getId(),
                item.getReceipt().getId(),
                item.getReceipt().getReceiptCode(),
                item.getShipment().getId(),
                item.getShipment().getShipmentCode(),
                item.getQuantityReceived(),
                item.getReceipt().getReceivedBy() != null ? item.getReceipt().getReceivedBy().getId() : null,
                item.getReceipt().getReceivedBy() != null ? item.getReceipt().getReceivedBy().getFullName() : null,
                item.getReceipt().getReceivedAt()
        );
    }

    private TransformationEvent toTransformationEvent(TransformationInputEntity input) {

        return new TransformationEvent(
                input.getTransformation().getId(),
                input.getTransformation().getTransformationCode(),
                input.getTransformation().getTransformationType(),
                input.getTransformation().getStatus(),
                "INPUT",
                input.getLot().getId(),
                input.getLot().getLotCode(),
                input.getQuantityConsumed(),
                input.getTransformation().getPerformedAt()
        );
    }

    private TransformationEvent toTransformationEvent(TransformationOutputEntity output) {

        return new TransformationEvent(
                output.getTransformation().getId(),
                output.getTransformation().getTransformationCode(),
                output.getTransformation().getTransformationType(),
                output.getTransformation().getStatus(),
                "OUTPUT",
                output.getLot().getId(),
                output.getLot().getLotCode(),
                output.getQuantityProduced(),
                output.getTransformation().getPerformedAt()
        );
    }

    private IncidentEvent toIncidentEvent(IncidentEntity incident) {

        return new IncidentEvent(
                incident.getId(),
                incident.getIncidentCode(),
                incident.getIncidentType(),
                incident.getSeverity(),
                incident.getStatus(),
                incident.getDescription(),
                incident.getResolution(),
                incident.getCreatedAt(),
                incident.getResolvedAt()
        );
    }

    private BoxInfo toBoxInfo(BoxLotEntity boxLot) {

        BoxEntity box = boxLot.getBox();
        PalletBoxEntity palletBox = palletBoxRepository.findByBoxId(box.getId()).orElse(null);
        PalletEntity pallet = palletBox != null ? palletBox.getPallet() : null;

        return new BoxInfo(
                box.getId(),
                box.getBoxCode(),
                box.getStatus(),
                pallet != null ? pallet.getId() : null,
                pallet != null ? pallet.getPalletCode() : null,
                boxLot.getQuantity()
        );
    }

    private void assertLotVisibility(LotEntity lot) {

        if (!isLotVisible(lot)) {
            throw new ApplicationException(ErrorMessage.ACCESS_DENIED, lot.getId());
        }
    }

    private boolean isLotVisible(LotEntity lot) {

        if (currentUserService.isSuperAdmin()) {
            return true;
        }

        UUID companyId = currentUserService.requireCurrentCompanyId();

        return lot.getOriginCompany().getId().equals(companyId)
                || inventoryBalanceRepository.existsByCompanyIdAndLotId(companyId, lot.getId());
    }

    private boolean isShipmentVisible(ShipmentEntity shipment, UUID companyFilter) {

        if (companyFilter == null) {
            return true;
        }

        return shipment.getOriginCompany().getId().equals(companyFilter)
                || shipment.getDestinationCompany().getId().equals(companyFilter)
                || (shipment.getPreviousCompany() != null
                && shipment.getPreviousCompany().getId().equals(companyFilter));
    }

    private boolean isShipmentHistorical(ShipmentEntity shipment) {

        return !ShipmentStatus.DRAFT.equals(shipment.getStatus())
                && !ShipmentStatus.CANCELLED.equals(shipment.getStatus());
    }

    private boolean isTransformationVisible(UUID transformationCompanyId, UUID companyFilter) {
        return companyFilter == null || transformationCompanyId.equals(companyFilter);
    }

    private boolean isCompanyVisible(UUID companyId, UUID companyFilter) {
        return companyFilter == null || companyId.equals(companyFilter);
    }

    private String signedQuantity(BigDecimal quantity) {
        return (quantity.signum() > 0 ? "+" : "") + quantity.toPlainString();
    }

    private LotEntity findLotOrThrow(UUID id) {
        return lotRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.LOT_NOT_FOUND_ID, id));
    }

    private BoxEntity findBoxOrThrow(UUID id) {
        return boxRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.BOX_NOT_FOUND_ID, id));
    }

    private PalletEntity findPalletOrThrow(UUID id) {
        return palletRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.PALLET_NOT_FOUND_ID, id));
    }
}
