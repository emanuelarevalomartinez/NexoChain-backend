package com.nexo_chain.modules.receipts.dto;

import com.nexo_chain.modules.receipts.entity.ReceiptEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ReceiptResponseDTO(
        UUID id,
        String receiptCode,
        UUID shipmentId,
        String shipmentCode,
        UUID originCompanyId,
        String originCompanyName,
        UUID destinationCompanyId,
        String destinationCompanyName,
        Boolean finalReceipt,
        String notes,
        UUID receivedById,
        String receivedByName,
        LocalDateTime receivedAt,
        LocalDateTime createdAt,
        List<ReceiptItemResponseDTO> items
) {

    public static ReceiptResponseDTO fromEntity(ReceiptEntity receipt, List<ReceiptItemResponseDTO> items) {

        return new ReceiptResponseDTO(
                receipt.getId(),
                receipt.getReceiptCode(),
                receipt.getShipment() != null ? receipt.getShipment().getId() : null,
                receipt.getShipment() != null ? receipt.getShipment().getShipmentCode() : null,
                receipt.getShipment() != null && receipt.getShipment().getOriginCompany() != null
                        ? receipt.getShipment().getOriginCompany().getId() : null,
                receipt.getShipment() != null && receipt.getShipment().getOriginCompany() != null
                        ? receipt.getShipment().getOriginCompany().getName() : null,
                receipt.getShipment() != null && receipt.getShipment().getDestinationCompany() != null
                        ? receipt.getShipment().getDestinationCompany().getId() : null,
                receipt.getShipment() != null && receipt.getShipment().getDestinationCompany() != null
                        ? receipt.getShipment().getDestinationCompany().getName() : null,
                receipt.getFinalReceipt(),
                receipt.getNotes(),
                receipt.getReceivedBy() != null ? receipt.getReceivedBy().getId() : null,
                receipt.getReceivedBy() != null ? receipt.getReceivedBy().getFullName() : null,
                receipt.getReceivedAt(),
                receipt.getCreatedAt(),
                items
        );
    }
}
