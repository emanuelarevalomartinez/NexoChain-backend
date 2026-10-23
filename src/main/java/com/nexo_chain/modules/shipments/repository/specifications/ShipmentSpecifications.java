package com.nexo_chain.modules.shipments.repository.specifications;

import com.nexo_chain.modules.shipments.entity.ShipmentEntity;
import com.nexo_chain.modules.shipments.enums.ShipmentStatus;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public class ShipmentSpecifications {

    public static Specification<ShipmentEntity> hasSearchTerm(String searchTerm) {
        return (root, query, criteriaBuilder) -> {
            if (searchTerm == null || searchTerm.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            String pattern = "%" + searchTerm.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("shipmentCode")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("notes")), pattern),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.join("originCompany", JoinType.LEFT).get("name")), pattern),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.join("destinationCompany", JoinType.LEFT).get("name")), pattern)
            );
        };
    }

    public static Specification<ShipmentEntity> belongsToCompany(UUID companyId) {
        return (root, query, criteriaBuilder) -> {
            if (companyId == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.or(
                    criteriaBuilder.equal(root.get("originCompany").get("id"), companyId),
                    criteriaBuilder.equal(root.get("destinationCompany").get("id"), companyId),
                    criteriaBuilder.equal(root.get("previousCompany").get("id"), companyId)
            );
        };
    }

    public static Specification<ShipmentEntity> hasStatus(ShipmentStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }

    public static Specification<ShipmentEntity> hasOriginCompany(UUID companyId) {
        return (root, query, criteriaBuilder) -> {
            if (companyId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("originCompany").get("id"), companyId);
        };
    }

    public static Specification<ShipmentEntity> hasDestinationCompany(UUID companyId) {
        return (root, query, criteriaBuilder) -> {
            if (companyId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("destinationCompany").get("id"), companyId);
        };
    }
}
