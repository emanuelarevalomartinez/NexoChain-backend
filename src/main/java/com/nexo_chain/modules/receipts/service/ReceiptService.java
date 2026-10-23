package com.nexo_chain.modules.receipts.service;

import com.nexo_chain.modules.receipts.dto.CreateReceiptDTO;
import com.nexo_chain.modules.receipts.dto.ReceiptItemResponseDTO;
import com.nexo_chain.modules.receipts.dto.ReceiptResponseDTO;
import com.nexo_chain.modules.receipts.dto.ReceiptSearchParams;
import com.nexo_chain.shared.response.PageResponse;

import java.util.List;
import java.util.UUID;

public interface ReceiptService {

    ReceiptResponseDTO createReceipt(CreateReceiptDTO createReceiptDTO);

    ReceiptResponseDTO findReceiptById(UUID id);

    List<ReceiptResponseDTO> findReceiptsByShipment(UUID shipmentId);

    List<ReceiptItemResponseDTO> findItemsByReceipt(UUID receiptId);

    PageResponse<ReceiptResponseDTO> findAllReceipts(int page, int size);

    PageResponse<ReceiptResponseDTO> searchReceipts(ReceiptSearchParams params);
}
