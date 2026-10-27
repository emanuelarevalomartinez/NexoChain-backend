package com.nexo_chain.modules.audit_logs.service;

import com.nexo_chain.modules.audit_logs.dto.AuditLogResponseDTO;
import com.nexo_chain.modules.audit_logs.dto.AuditLogSearchParams;
import com.nexo_chain.shared.response.PageResponse;

import java.util.Map;
import java.util.UUID;

public interface AuditLogService {

    void record(String action, String entityType, UUID entityId,
                UUID companyId, UUID userId, Map<String, Object> details);

    void recordFailure(String action, String entityType, UUID entityId,
                       UUID companyId, UUID userId, Map<String, Object> details);

    AuditLogResponseDTO findAuditLogById(UUID id);

    PageResponse<AuditLogResponseDTO> findAllAuditLogs(int page, int size);

    PageResponse<AuditLogResponseDTO> searchAuditLogs(AuditLogSearchParams params);
}
