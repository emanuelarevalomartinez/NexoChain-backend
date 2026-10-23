package com.nexo_chain.modules.audit_logs.repository.specifications;

import com.nexo_chain.modules.audit_logs.entity.AuditLogEntity;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public class AuditLogSpecifications {

    public static Specification<AuditLogEntity> hasSearchTerm(String searchTerm) {
        return (root, query, criteriaBuilder) -> {
            if (searchTerm == null || searchTerm.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            String pattern = "%" + searchTerm.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("action")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("entityType")), pattern)
            );
        };
    }

    public static Specification<AuditLogEntity> belongsToCompany(UUID companyId) {
        return (root, query, criteriaBuilder) -> {
            if (companyId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("company").get("id"), companyId);
        };
    }

    public static Specification<AuditLogEntity> hasAction(String action) {
        return (root, query, criteriaBuilder) -> {
            if (action == null || action.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("action"), action);
        };
    }

    public static Specification<AuditLogEntity> hasEntityType(String entityType) {
        return (root, query, criteriaBuilder) -> {
            if (entityType == null || entityType.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("entityType"), entityType);
        };
    }

    public static Specification<AuditLogEntity> hasEntityId(UUID entityId) {
        return (root, query, criteriaBuilder) -> {
            if (entityId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("entityId"), entityId);
        };
    }
}
