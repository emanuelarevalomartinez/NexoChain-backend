package com.nexo_chain.modules.audit_logs.controller;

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

@RestController
@RequestMapping("/audit-logs")
@AllArgsConstructor
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<AuditLogResponseDTO>>> findAllAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<AuditLogResponseDTO> logs = auditLogService.findAllAuditLogs(page, size);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, logs);
    }

    @GetMapping("/search")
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
    public ResponseEntity<ApiResponse<AuditLogResponseDTO>> findAuditLogById(@PathVariable UUID id) {

        AuditLogResponseDTO log = auditLogService.findAuditLogById(id);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, log);
    }
}
