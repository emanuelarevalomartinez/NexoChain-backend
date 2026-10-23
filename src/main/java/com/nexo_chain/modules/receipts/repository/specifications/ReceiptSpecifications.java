package com.nexo_chain.modules.receipts.repository.specifications;

import com.nexo_chain.modules.receipts.entity.ReceiptEntity;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public class ReceiptSpecifications {

    public static Specification<ReceiptEntity> hasSearchTerm(String searchTerm) {
        return (root, query, criteriaBuilder) -> {
            if (searchTerm == null || searchTerm.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            String pattern = "%" + searchTerm.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("receiptCode")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("notes")), pattern),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(
                                    root.join("shipment", JoinType.LEFT).get("shipmentCode")), pattern)
            );
        };
    }

    public static Specification<ReceiptEntity> belongsToCompany(UUID companyId) {
        return (root, query, criteriaBuilder) -> {
            if (companyId == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.or(
                    criteriaBuilder.equal(root.get("shipment").get("originCompany").get("id"), companyId),
                    criteriaBuilder.equal(root.get("shipment").get("destinationCompany").get("id"), companyId)
            );
        };
    }

    public static Specification<ReceiptEntity> hasShipment(UUID shipmentId) {
        return (root, query, criteriaBuilder) -> {
            if (shipmentId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("shipment").get("id"), shipmentId);
        };
    }

    public static Specification<ReceiptEntity> hasFinalReceipt(Boolean finalReceipt) {
        return (root, query, criteriaBuilder) -> {
            if (finalReceipt == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("finalReceipt"), finalReceipt);
        };
    }
}
