package com.nexo_chain.modules.receipt_items.repository;

import com.nexo_chain.modules.receipt_items.entity.ReceiptItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Repository
public interface ReceiptItemRepository extends JpaRepository<ReceiptItemEntity, UUID> {

    List<ReceiptItemEntity> findAllByReceiptId(UUID receiptId);

    List<ReceiptItemEntity> findAllByShipmentItemId(UUID shipmentItemId);

    List<ReceiptItemEntity> findAllByShipmentItem_Lot_Id(UUID lotId);

    @Query("""
            select coalesce(sum(ri.quantityReceived), 0)
            from ReceiptItemEntity ri
            where ri.shipmentItem.id = :shipmentItemId
            """)
    BigDecimal sumQuantityReceivedByShipmentItemId(@Param("shipmentItemId") UUID shipmentItemId);
}
