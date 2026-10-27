package com.nexo_chain.modules.categories.repository;

import com.nexo_chain.modules.categories.entity.CategoryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, UUID>, JpaSpecificationExecutor<CategoryEntity> {

    Optional<CategoryEntity> findByCompanyIdAndName(UUID companyId, String name);

    boolean existsByCompanyId(UUID companyId);

    @Query("SELECT c FROM CategoryEntity c")
    Page<CategoryEntity> findAllCategoriesPaged(Pageable pageable);
}
