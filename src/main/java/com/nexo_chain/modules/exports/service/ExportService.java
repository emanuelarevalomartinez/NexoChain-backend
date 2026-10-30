package com.nexo_chain.modules.exports.service;

import org.springframework.http.ResponseEntity;

import java.util.UUID;

public interface ExportService {

    ResponseEntity<byte[]> exportProducts(String format, Integer page, Integer size);

    ResponseEntity<byte[]> exportLots(String format, Integer page, Integer size);

    ResponseEntity<byte[]> exportShipments(String format, Integer page, Integer size);

    ResponseEntity<byte[]> exportIncidents(String format, Integer page, Integer size);

    ResponseEntity<byte[]> exportInventoryMovements(String format, Integer page, Integer size);

    ResponseEntity<byte[]> exportAuditLogs(String format, Integer page, Integer size);

    ResponseEntity<byte[]> exportLotTraceability(UUID lotId, String format);
}
