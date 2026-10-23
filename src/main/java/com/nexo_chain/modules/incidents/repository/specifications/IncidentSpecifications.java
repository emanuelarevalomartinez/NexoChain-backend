package com.nexo_chain.modules.incidents.repository.specifications;

import com.nexo_chain.modules.incidents.entity.IncidentEntity;
import com.nexo_chain.modules.incidents.enums.IncidentSeverity;
import com.nexo_chain.modules.incidents.enums.IncidentStatus;
import com.nexo_chain.modules.incidents.enums.IncidentType;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public class IncidentSpecifications {

    public static Specification<IncidentEntity> hasSearchTerm(String searchTerm) {
        return (root, query, criteriaBuilder) -> {
            if (searchTerm == null || searchTerm.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            String pattern = "%" + searchTerm.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("incidentCode")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("resolution")), pattern)
            );
        };
    }

    public static Specification<IncidentEntity> belongsToCompany(UUID companyId) {
        return (root, query, criteriaBuilder) -> {
            if (companyId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("company").get("id"), companyId);
        };
    }

    public static Specification<IncidentEntity> hasStatus(IncidentStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }

    public static Specification<IncidentEntity> hasSeverity(IncidentSeverity severity) {
        return (root, query, criteriaBuilder) -> {
            if (severity == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("severity"), severity);
        };
    }

    public static Specification<IncidentEntity> hasType(IncidentType type) {
        return (root, query, criteriaBuilder) -> {
            if (type == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("incidentType"), type);
        };
    }

    public static Specification<IncidentEntity> hasLot(UUID lotId) {
        return (root, query, criteriaBuilder) -> {
            if (lotId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("lot").get("id"), lotId);
        };
    }

    public static Specification<IncidentEntity> hasShipment(UUID shipmentId) {
        return (root, query, criteriaBuilder) -> {
            if (shipmentId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("shipment").get("id"), shipmentId);
        };
    }
}
