package com.nexo_chain.modules.inventory.entity;

import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.lots.entity.LotEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "inventory_balances",
        indexes = {
                @Index(name = "ix_ib_lot", columnList = "lot_id"),
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_ib_company_lot",
                        columnNames = {"company_id", "lot_id"}
                )
        }
)
@Check(constraints = "quantity_available >= 0")
@Getter
@Setter
public class InventoryBalanceEntity {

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
            foreignKey = @ForeignKey(name = "fk_ib_company")
    )
    private CompanyEntity company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "lot_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_ib_lot")
    )
    private LotEntity lot;

    @Column(name = "quantity_available", nullable = false, precision = 18, scale = 4)
    private BigDecimal quantityAvailable;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
