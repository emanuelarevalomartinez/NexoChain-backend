package com.nexo_chain.modules.audit_logs.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.nexo_chain.modules.audit_logs.dto.AuditLogResponseDTO;
import com.nexo_chain.modules.audit_logs.dto.AuditLogSearchParams;
import com.nexo_chain.modules.audit_logs.service.AuditLogService;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Audit Logs", description = "Query the system action trail and its details.")
@RestController
@RequestMapping("/audit-logs")
@AllArgsConstructor
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    @Operation(summary = "List audit logs", description = "List audit logs. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PageResponse<AuditLogResponseDTO>>> findAllAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<AuditLogResponseDTO> logs = auditLogService.findAllAuditLogs(page, size);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, logs);
    }

    @GetMapping("/search")
    @Operation(summary = "Search audit logs", description = "Search audit logs. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PageResponse<AuditLogResponseDTO>>> searchAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "false") boolean ascending,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) UUID entityId,
            @RequestParam(required = false) UUID companyId
    ) {

        AuditLogSearchParams params = new AuditLogSearchParams(
                page, size, ascending, searchTerm, action, entityType, entityId, companyId
        );

        PageResponse<AuditLogResponseDTO> logs = auditLogService.searchAuditLogs(params);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, logs);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get audit log by ID", description = "Get audit log by ID. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<AuditLogResponseDTO>> findAuditLogById(@PathVariable UUID id) {

        AuditLogResponseDTO log = auditLogService.findAuditLogById(id);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, log);
    }
}
