package com.nexo_chain.modules.shipment_items.repository;

import com.nexo_chain.modules.shipment_items.entity.ShipmentItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShipmentItemRepository extends JpaRepository<ShipmentItemEntity, UUID> {

    List<ShipmentItemEntity> findAllByShipmentId(UUID shipmentId);

    Optional<ShipmentItemEntity> findByIdAndShipmentId(UUID id, UUID shipmentId);

    boolean existsByShipmentIdAndLotId(UUID shipmentId, UUID lotId);

    List<ShipmentItemEntity> findAllByLotId(UUID lotId);
}
