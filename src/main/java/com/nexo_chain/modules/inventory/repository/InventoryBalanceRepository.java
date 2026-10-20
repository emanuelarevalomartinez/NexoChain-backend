package com.nexo_chain.modules.inventory.repository;

import com.nexo_chain.modules.inventory.entity.InventoryBalanceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryBalanceRepository
        extends JpaRepository<InventoryBalanceEntity, UUID>, JpaSpecificationExecutor<InventoryBalanceEntity> {

    Optional<InventoryBalanceEntity> findByCompanyIdAndLotId(UUID companyId, UUID lotId);
}
