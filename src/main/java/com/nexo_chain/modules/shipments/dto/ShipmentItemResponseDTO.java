package com.nexo_chain.modules.shipments.dto;

import com.nexo_chain.modules.shipment_items.entity.ShipmentItemEntity;

import java.math.BigDecimal;
import java.util.UUID;

public record ShipmentItemResponseDTO(
        UUID id,
        UUID shipmentId,
        UUID lotId,
        String lotCode,
        UUID productId,
        String productName,
        BigDecimal quantityDispatched,
        BigDecimal quantityReceived,
        BigDecimal quantityPending
) {

    public static ShipmentItemResponseDTO fromEntity(ShipmentItemEntity item, BigDecimal quantityReceived) {

        BigDecimal received = quantityReceived != null ? quantityReceived : BigDecimal.ZERO;
        BigDecimal pending = item.getQuantityDispatched() != null
                ? item.getQuantityDispatched().subtract(received)
                : BigDecimal.ZERO;

        return new ShipmentItemResponseDTO(
                item.getId(),
                item.getShipment() != null ? item.getShipment().getId() : null,
                item.getLot() != null ? item.getLot().getId() : null,
                item.getLot() != null ? item.getLot().getLotCode() : null,
                item.getLot() != null && item.getLot().getProduct() != null
                        ? item.getLot().getProduct().getId() : null,
                item.getLot() != null && item.getLot().getProduct() != null
                        ? item.getLot().getProduct().getName() : null,
                item.getQuantityDispatched(),
                received,
                pending
        );
    }
}
