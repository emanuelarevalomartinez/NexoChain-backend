package com.nexo_chain.modules.shipments.repository;

import com.nexo_chain.modules.shipments.entity.ShipmentEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShipmentRepository
        extends JpaRepository<ShipmentEntity, UUID>, JpaSpecificationExecutor<ShipmentEntity> {

    Optional<ShipmentEntity> findByShipmentCode(String shipmentCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select shipment from ShipmentEntity shipment where shipment.id = :id")
    Optional<ShipmentEntity> findByIdForUpdate(@Param("id") UUID id);
}
