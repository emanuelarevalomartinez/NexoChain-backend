package com.nexo_chain.modules.pallets.repository.specifications;

import com.nexo_chain.modules.pallets.entity.PalletEntity;
import com.nexo_chain.modules.pallets.enums.PalletStatus;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public class PalletSpecifications {

    public static Specification<PalletEntity> hasSearchTerm(String searchTerm) {
        return (root, query, criteriaBuilder) -> {
            if (searchTerm == null || searchTerm.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("palletCode")),
                    "%" + searchTerm.toLowerCase() + "%"
            );
        };
    }

    public static Specification<PalletEntity> belongsToCompany(UUID companyId) {
        return (root, query, criteriaBuilder) -> {
            if (companyId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("company").get("id"), companyId);
        };
    }

    public static Specification<PalletEntity> hasStatus(PalletStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }
}
