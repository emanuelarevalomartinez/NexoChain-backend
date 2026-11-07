package com.nexo_chain.modules.receipts.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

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

@Tag(name = "Receipts", description = "Full or partial shipment receipts and receipt item queries.")
@RestController
@RequestMapping("/receipts")
@AllArgsConstructor
public class ReceiptController {

    private final ReceiptService receiptService;

    @PostMapping
    @Operation(summary = "Create receipt", description = "Create receipt. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created successfully")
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
    @Operation(summary = "List receipts", description = "List receipts. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PageResponse<ReceiptResponseDTO>>> findAllReceipts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<ReceiptResponseDTO> receipts = receiptService.findAllReceipts(page, size);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, receipts);
    }

    @GetMapping("/search")
    @Operation(summary = "Search receipts", description = "Search receipts. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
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
    @Operation(summary = "List receipts for a shipment", description = "List receipts for a shipment. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<List<ReceiptResponseDTO>>> findReceiptsByShipment(
            @PathVariable UUID shipmentId
    ) {

        List<ReceiptResponseDTO> receipts = receiptService.findReceiptsByShipment(shipmentId);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, receipts);
    }

    @GetMapping("/{id}/items")
    @Operation(summary = "List receipt items", description = "List receipt items. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<List<ReceiptItemResponseDTO>>> findReceiptItems(
            @PathVariable UUID id
    ) {

        List<ReceiptItemResponseDTO> items = receiptService.findItemsByReceipt(id);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, items);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get receipt by ID", description = "Get receipt by ID. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<ReceiptResponseDTO>> findReceiptById(@PathVariable UUID id) {

        ReceiptResponseDTO receipt = receiptService.findReceiptById(id);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, receipt);
    }
}
