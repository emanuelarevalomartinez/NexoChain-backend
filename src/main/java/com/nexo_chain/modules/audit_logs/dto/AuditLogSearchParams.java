package com.nexo_chain.modules.audit_logs.dto;

import java.util.UUID;

public record AuditLogSearchParams(
        int page,
        int size,
        boolean ascending,
        String searchTerm,
        String action,
        String entityType,
        UUID entityId,
        UUID companyId
) {
}
