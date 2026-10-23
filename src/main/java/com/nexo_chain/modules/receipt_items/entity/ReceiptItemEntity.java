package com.nexo_chain.modules.receipt_items.entity;

import com.nexo_chain.modules.receipts.entity.ReceiptEntity;
import com.nexo_chain.modules.shipment_items.entity.ShipmentItemEntity;
import com.nexo_chain.modules.shipments.entity.ShipmentEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
        name = "receipt_items",
        indexes = {
                @Index(name = "ix_ri_item", columnList = "shipment_item_id"),
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_ri_item",
                        columnNames = {"receipt_id", "shipment_item_id"}
                )
        }
)
@Check(constraints = "quantity_received >= 0")
@Getter
@Setter
public class ReceiptItemEntity {

    @Id
    @UuidGenerator
    @Column(
            name = "id",
            nullable = false,
            updatable = false,
            columnDefinition = "UUID DEFAULT gen_random_uuid()"
    )
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "receipt_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_ri_receipt")
    )
    private ReceiptEntity receipt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "shipment_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_ri_shipment")
    )
    private ShipmentEntity shipment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "shipment_item_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_ri_shipment_item")
    )
    private ShipmentItemEntity shipmentItem;

    @Column(name = "quantity_received", nullable = false, precision = 18, scale = 4)
    private BigDecimal quantityReceived;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
