package com.nexo_chain.modules.product_components.repository.specifications;

import com.nexo_chain.modules.product_components.entity.ProductComponentEntity;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public class ProductComponentSpecifications {

    public static Specification<ProductComponentEntity> hasSearchTerm(String searchTerm) {
        return (root, query, criteriaBuilder) -> {
            if (searchTerm == null || searchTerm.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            String pattern = "%" + searchTerm.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.join("product", JoinType.INNER).get("name")), pattern),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.join("product", JoinType.INNER).get("sku")), pattern),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.join("componentProduct", JoinType.INNER).get("name")), pattern),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.join("componentProduct", JoinType.INNER).get("sku")), pattern)
            );
        };
    }

    public static Specification<ProductComponentEntity> belongsToCompany(UUID companyId) {
        return (root, query, criteriaBuilder) -> {
            if (companyId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("product").get("company").get("id"), companyId);
        };
    }

    public static Specification<ProductComponentEntity> hasProductActive(Boolean active) {
        return (root, query, criteriaBuilder) -> {
            if (active == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("product").get("active"), active);
        };
    }

    public static Specification<ProductComponentEntity> belongsToProduct(UUID productId) {
        return (root, query, criteriaBuilder) -> {
            if (productId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("product").get("id"), productId);
        };
    }
}
