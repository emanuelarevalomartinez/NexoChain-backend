package com.nexo_chain.modules.audit_logs.dto;

import com.nexo_chain.modules.audit_logs.entity.AuditLogEntity;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public record AuditLogResponseDTO(
        UUID id,
        UUID companyId,
        String companyName,
        UUID userId,
        String userName,
        String action,
        String entityType,
        UUID entityId,
        Map<String, Object> details,
        LocalDateTime createdAt
) {

    public static AuditLogResponseDTO fromEntity(AuditLogEntity log) {

        return new AuditLogResponseDTO(
                log.getId(),
                log.getCompany() != null ? log.getCompany().getId() : null,
                log.getCompany() != null ? log.getCompany().getName() : null,
                log.getUser() != null ? log.getUser().getId() : null,
                log.getUser() != null ? log.getUser().getFullName() : null,
                log.getAction(),
                log.getEntityType(),
                log.getEntityId(),
                log.getDetails(),
                log.getCreatedAt()
        );
    }
}
