package com.nexo_chain.modules.receipts.controller;

import com.nexo_chain.modules.receipts.dto.CreateReceiptDTO;
import com.nexo_chain.modules.receipts.dto.ReceiptItemResponseDTO;
import com.nexo_chain.modules.receipts.dto.ReceiptResponseDTO;
import com.nexo_chain.modules.receipts.dto.ReceiptSearchParams;
import com.nexo_chain.modules.receipts.service.ReceiptService;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/receipts")
@AllArgsConstructor
public class ReceiptController {

    private final ReceiptService receiptService;

    @PostMapping
    public ResponseEntity<ApiResponse<ReceiptResponseDTO>> createReceipt(
            @Valid @RequestBody CreateReceiptDTO createReceiptDTO
    ) {

        ReceiptResponseDTO receipt = receiptService.createReceipt(createReceiptDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Receipt created successfully",
                receipt
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ReceiptResponseDTO>>> findAllReceipts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<ReceiptResponseDTO> receipts = receiptService.findAllReceipts(page, size);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, receipts);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<ReceiptResponseDTO>>> searchReceipts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "false") boolean ascending,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) UUID shipmentId,
            @RequestParam(required = false) Boolean finalReceipt
    ) {

        ReceiptSearchParams params = new ReceiptSearchParams(
                page, size, ascending, searchTerm, shipmentId, finalReceipt
        );

        PageResponse<ReceiptResponseDTO> receipts = receiptService.searchReceipts(params);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, receipts);
    }

    @GetMapping("/shipments/{shipmentId}")
    public ResponseEntity<ApiResponse<List<ReceiptResponseDTO>>> findReceiptsByShipment(
            @PathVariable UUID shipmentId
    ) {

        List<ReceiptResponseDTO> receipts = receiptService.findReceiptsByShipment(shipmentId);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, receipts);
    }

    @GetMapping("/{id}/items")
    public ResponseEntity<ApiResponse<List<ReceiptItemResponseDTO>>> findReceiptItems(
            @PathVariable UUID id
    ) {

        List<ReceiptItemResponseDTO> items = receiptService.findItemsByReceipt(id);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, items);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReceiptResponseDTO>> findReceiptById(@PathVariable UUID id) {

        ReceiptResponseDTO receipt = receiptService.findReceiptById(id);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, receipt);
    }
}
