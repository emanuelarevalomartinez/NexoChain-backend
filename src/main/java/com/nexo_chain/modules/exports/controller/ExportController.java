package com.nexo_chain.modules.exports.controller;

import com.nexo_chain.modules.exports.service.ExportService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/exports")
@AllArgsConstructor
public class ExportController {

    private final ExportService exportService;

    @GetMapping("/products")
    public ResponseEntity<byte[]> exportProducts(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return exportService.exportProducts(format, page, size);
    }

    @GetMapping("/lots")
    public ResponseEntity<byte[]> exportLots(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return exportService.exportLots(format, page, size);
    }

    @GetMapping("/shipments")
    public ResponseEntity<byte[]> exportShipments(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return exportService.exportShipments(format, page, size);
    }

    @GetMapping("/incidents")
    public ResponseEntity<byte[]> exportIncidents(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return exportService.exportIncidents(format, page, size);
    }

    @GetMapping("/inventory-movements")
    public ResponseEntity<byte[]> exportInventoryMovements(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return exportService.exportInventoryMovements(format, page, size);
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<byte[]> exportAuditLogs(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return exportService.exportAuditLogs(format, page, size);
    }

    @GetMapping("/traceability/lots/{id}")
    public ResponseEntity<byte[]> exportLotTraceability(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "csv") String format
    ) {
        return exportService.exportLotTraceability(id, format);
    }
}
