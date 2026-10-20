package com.nexo_chain.modules.products.repository.specifications;

import com.nexo_chain.modules.products.entity.ProductEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

public record ProductSpecificationQuery(
        Specification<ProductEntity> specification,
        Pageable pageable
) {
}
