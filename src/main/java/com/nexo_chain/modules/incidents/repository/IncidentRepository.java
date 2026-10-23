package com.nexo_chain.modules.incidents.repository;

import com.nexo_chain.modules.incidents.entity.IncidentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IncidentRepository
        extends JpaRepository<IncidentEntity, UUID>, JpaSpecificationExecutor<IncidentEntity> {

    Optional<IncidentEntity> findByIncidentCode(String incidentCode);

    List<IncidentEntity> findAllByLotIdOrderByCreatedAtDesc(UUID lotId);

    boolean existsByShipmentId(UUID shipmentId);

    boolean existsByReceiptId(UUID receiptId);
}
