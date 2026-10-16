package com.nexo_chain.modules.companies.repository;

import com.nexo_chain.modules.companies.entity.CompanyEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CompanyRepository extends JpaRepository<CompanyEntity, UUID>, JpaSpecificationExecutor<CompanyEntity> {

    Optional<CompanyEntity> findByName(String name);

    Optional<CompanyEntity> findByTaxIdentifier(String taxIdentifier);

    Optional<CompanyEntity> findByEmail(String email);

    Optional<CompanyEntity> findByPhone(String phone);

    @Query("SELECT c FROM CompanyEntity c")
    Page<CompanyEntity> findAllCompaniesPaged(Pageable pageable);
}
