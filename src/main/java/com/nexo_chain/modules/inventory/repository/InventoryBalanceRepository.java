package com.nexo_chain.modules.inventory.repository;

import com.nexo_chain.modules.inventory.entity.InventoryBalanceEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryBalanceRepository
        extends JpaRepository<InventoryBalanceEntity, UUID>, JpaSpecificationExecutor<InventoryBalanceEntity> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<InventoryBalanceEntity> findByCompanyIdAndLotId(UUID companyId, UUID lotId);

    boolean existsByCompanyIdAndLotId(UUID companyId, UUID lotId);

    List<InventoryBalanceEntity> findAllByLotId(UUID lotId);

    List<InventoryBalanceEntity> findAllByLotIdAndCompanyId(UUID lotId, UUID companyId);

    @Query("SELECT COALESCE(SUM(b.quantityAvailable), 0) FROM InventoryBalanceEntity b WHERE (:companyId IS NULL OR b.company.id = :companyId)")
    java.math.BigDecimal sumQuantityAvailable(@Param("companyId") UUID companyId);
}
