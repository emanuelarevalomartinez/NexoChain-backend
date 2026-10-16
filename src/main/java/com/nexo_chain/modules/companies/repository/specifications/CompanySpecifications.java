package com.nexo_chain.modules.companies.repository.specifications;

import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.enums.CompanyStatus;
import org.springframework.data.jpa.domain.Specification;

public class CompanySpecifications {

    public static Specification<CompanyEntity> hasName(String name) {
        return (root, query, criteriaBuilder) -> {
            if (name == null || name.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("name")),
                    "%" + name.toLowerCase() + "%"
            );
        };
    }

    public static Specification<CompanyEntity> isActive() {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("status"), CompanyStatus.ACTIVE);
    }
}
