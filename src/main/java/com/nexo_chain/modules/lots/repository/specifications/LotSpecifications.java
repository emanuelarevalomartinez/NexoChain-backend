package com.nexo_chain.modules.lots.repository.specifications;

import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.enums.LotQuality;
import com.nexo_chain.modules.lots.enums.LotStatus;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public class LotSpecifications {

    public static Specification<LotEntity> hasSearchTerm(String searchTerm) {
        return (root, query, criteriaBuilder) -> {
            if (searchTerm == null || searchTerm.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            String pattern = "%" + searchTerm.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("lotCode")), pattern),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.join("product", JoinType.INNER).get("name")), pattern),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.join("product", JoinType.INNER).get("sku")), pattern)
            );
        };
    }

    public static Specification<LotEntity> belongsToCompany(UUID companyId) {
        return (root, query, criteriaBuilder) -> {
            if (companyId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("originCompany").get("id"), companyId);
        };
    }

    public static Specification<LotEntity> belongsToProduct(UUID productId) {
        return (root, query, criteriaBuilder) -> {
            if (productId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("product").get("id"), productId);
        };
    }

    public static Specification<LotEntity> hasStatus(LotStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }

    public static Specification<LotEntity> hasQuality(LotQuality quality) {
        return (root, query, criteriaBuilder) -> {
            if (quality == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("quality"), quality);
        };
    }
}
