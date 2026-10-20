package com.nexo_chain.modules.inventory.repository;

import com.nexo_chain.modules.inventory.entity.InventoryMovementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface InventoryMovementRepository
        extends JpaRepository<InventoryMovementEntity, UUID>, JpaSpecificationExecutor<InventoryMovementEntity> {

    boolean existsByLotId(UUID lotId);
}
