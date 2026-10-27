package com.nexo_chain.modules.products.repository;

import com.nexo_chain.modules.products.entity.ProductEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, UUID>, JpaSpecificationExecutor<ProductEntity> {

    Optional<ProductEntity> findByCompanyIdAndSku(UUID companyId, String sku);

    boolean existsByCategoryId(UUID categoryId);

    boolean existsByCompanyId(UUID companyId);

    @Query("SELECT p FROM ProductEntity p")
    Page<ProductEntity> findAllProductsPaged(Pageable pageable);
}