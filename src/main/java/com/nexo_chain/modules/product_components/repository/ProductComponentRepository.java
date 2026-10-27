package com.nexo_chain.modules.product_components.repository;

import com.nexo_chain.modules.product_components.entity.ProductComponentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductComponentRepository extends JpaRepository<ProductComponentEntity, UUID>, JpaSpecificationExecutor<ProductComponentEntity> {

    Optional<ProductComponentEntity> findByProductIdAndComponentProductId(
            UUID productId,
            UUID componentProductId
    );

    boolean existsByComponentProductId(UUID componentProductId);

    List<ProductComponentEntity> findAllByProductIdOrderByCreatedAtAsc(UUID productId);

    @Modifying(flushAutomatically = true)
    @Query("DELETE FROM ProductComponentEntity pc WHERE pc.product.id = :productId")
    void deleteAllByProductId(@Param("productId") UUID productId);

    @Query("SELECT pc FROM ProductComponentEntity pc")
    Page<ProductComponentEntity> findAllProductComponentsPaged(Pageable pageable);
}