package com.nexo_chain.modules.inventory.repository.specifications;

import com.nexo_chain.modules.inventory.entity.InventoryMovementEntity;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public class InventoryMovementSpecifications {

    public static Specification<InventoryMovementEntity> hasSearchTerm(String searchTerm) {
        return (root, query, criteriaBuilder) -> {
            if (searchTerm == null || searchTerm.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            String pattern = "%" + searchTerm.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.join("lot", JoinType.INNER).get("lotCode")), pattern),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.join("lot", JoinType.INNER)
                                    .join("product", JoinType.INNER).get("name")), pattern),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.join("lot", JoinType.INNER)
                                    .join("product", JoinType.INNER).get("sku")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("notes")), pattern)
            );
        };
    }

    public static Specification<InventoryMovementEntity> belongsToCompany(UUID companyId) {
        return (root, query, criteriaBuilder) -> {
            if (companyId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("company").get("id"), companyId);
        };
    }
}
