package com.nexo_chain.modules.receipts.repository;

import com.nexo_chain.modules.receipts.entity.ReceiptEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReceiptRepository
        extends JpaRepository<ReceiptEntity, UUID>, JpaSpecificationExecutor<ReceiptEntity> {

    Optional<ReceiptEntity> findByReceiptCode(String receiptCode);

    boolean existsByShipmentIdAndFinalReceiptTrue(UUID shipmentId);

    boolean existsByShipmentId(UUID shipmentId);

    List<ReceiptEntity> findAllByShipmentIdOrderByReceivedAtDesc(UUID shipmentId);
}
