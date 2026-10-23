package com.nexo_chain.modules.receipts.entity;

import com.nexo_chain.modules.shipments.entity.ShipmentEntity;
import com.nexo_chain.modules.users.entity.UserEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "receipts",
        indexes = {
                @Index(name = "ix_receipts_shipment", columnList = "shipment_id"),
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_receipts_id_shipment",
                        columnNames = {"id", "shipment_id"}
                )
        }
)
@Getter
@Setter
public class ReceiptEntity {

    @Id
    @UuidGenerator
    @Column(
            name = "id",
            nullable = false,
            updatable = false,
            columnDefinition = "UUID DEFAULT gen_random_uuid()"
    )
    private UUID id;

    @Column(name = "receipt_code", nullable = false, unique = true, length = 80)
    private String receiptCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "shipment_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_receipts_shipment")
    )
    private ShipmentEntity shipment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "received_by",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_receipts_received_by")
    )
    private UserEntity receivedBy;

    @Column(name = "is_final", nullable = false)
    private Boolean finalReceipt;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "received_at", nullable = false)
    private LocalDateTime receivedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
