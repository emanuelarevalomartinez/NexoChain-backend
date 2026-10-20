package com.nexo_chain.modules.inventory.entity;

import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.inventory.enums.InventoryMovementType;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.users.entity.UserEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "inventory_movements",
        indexes = {
                @Index(name = "ix_im_company_lot", columnList = "company_id, lot_id, created_at"),
                @Index(name = "ix_im_lot", columnList = "lot_id, created_at"),
        }
)
@Check(constraints = "quantity <> 0")
@Getter
@Setter
public class InventoryMovementEntity {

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
            name = "company_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_im_company")
    )
    private CompanyEntity company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "lot_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_im_lot")
    )
    private LotEntity lot;

    @Enumerated(EnumType.STRING)
    @Column(name = "movement_type", nullable = false, length = 30)
    private InventoryMovementType movementType;

    @Column(name = "quantity", nullable = false, precision = 18, scale = 4)
    private BigDecimal quantity;

    @Column(name = "shipment_id")
    private UUID shipmentId;

    @Column(name = "receipt_id")
    private UUID receiptId;

    @Column(name = "transformation_id")
    private UUID transformationId;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "created_by",
            foreignKey = @ForeignKey(name = "fk_im_created_by")
    )
    private UserEntity createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
