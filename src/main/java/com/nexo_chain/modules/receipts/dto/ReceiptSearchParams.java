package com.nexo_chain.modules.receipts.dto;

import java.util.UUID;

public record ReceiptSearchParams(
        int page,
        int size,
        boolean ascending,
        String searchTerm,
        UUID shipmentId,
        Boolean finalReceipt
) {
}
