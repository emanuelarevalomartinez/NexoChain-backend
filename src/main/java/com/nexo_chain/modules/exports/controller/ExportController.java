package com.nexo_chain.modules.exports.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.nexo_chain.modules.exports.service.ExportService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Exports", description = "Download data as CSV, XLSX, or PDF.")
@RestController
@RequestMapping("/exports")
@AllArgsConstructor
public class ExportController {

    private final ExportService exportService;

    @GetMapping("/products")
    @Operation(summary = "Export products", description = "Export products. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<byte[]> exportProducts(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return exportService.exportProducts(format, page, size);
    }

    @GetMapping("/lots")
    @Operation(summary = "Export lots", description = "Export lots. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<byte[]> exportLots(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return exportService.exportLots(format, page, size);
    }

    @GetMapping("/shipments")
    @Operation(summary = "Export shipments", description = "Export shipments. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<byte[]> exportShipments(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return exportService.exportShipments(format, page, size);
    }

    @GetMapping("/incidents")
    @Operation(summary = "Export incidents", description = "Export incidents. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<byte[]> exportIncidents(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return exportService.exportIncidents(format, page, size);
    }

    @GetMapping("/inventory-movements")
    @Operation(summary = "Export inventory movements", description = "Export inventory movements. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<byte[]> exportInventoryMovements(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return exportService.exportInventoryMovements(format, page, size);
    }

    @GetMapping("/audit-logs")
    @Operation(summary = "Export audit logs", description = "Export audit logs. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<byte[]> exportAuditLogs(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return exportService.exportAuditLogs(format, page, size);
    }

    @GetMapping("/traceability/lots/{id}")
    @Operation(summary = "Export lot traceability", description = "Export lot traceability. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<byte[]> exportLotTraceability(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "csv") String format
    ) {
        return exportService.exportLotTraceability(id, format);
    }
}
