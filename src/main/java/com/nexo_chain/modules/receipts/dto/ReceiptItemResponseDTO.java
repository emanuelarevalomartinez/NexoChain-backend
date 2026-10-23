package com.nexo_chain.modules.receipts.dto;

import com.nexo_chain.modules.receipt_items.entity.ReceiptItemEntity;

import java.math.BigDecimal;
import java.util.UUID;

public record ReceiptItemResponseDTO(
        UUID id,
        UUID receiptId,
        UUID shipmentId,
        UUID shipmentItemId,
        UUID lotId,
        String lotCode,
        BigDecimal quantityDispatched,
        BigDecimal quantityReceived,
        String notes
) {

    public static ReceiptItemResponseDTO fromEntity(ReceiptItemEntity item) {

        return new ReceiptItemResponseDTO(
                item.getId(),
                item.getReceipt() != null ? item.getReceipt().getId() : null,
                item.getShipment() != null ? item.getShipment().getId() : null,
                item.getShipmentItem() != null ? item.getShipmentItem().getId() : null,
                item.getShipmentItem() != null && item.getShipmentItem().getLot() != null
                        ? item.getShipmentItem().getLot().getId() : null,
                item.getShipmentItem() != null && item.getShipmentItem().getLot() != null
                        ? item.getShipmentItem().getLot().getLotCode() : null,
                item.getShipmentItem() != null ? item.getShipmentItem().getQuantityDispatched() : null,
                item.getQuantityReceived(),
                item.getNotes()
        );
    }
}
