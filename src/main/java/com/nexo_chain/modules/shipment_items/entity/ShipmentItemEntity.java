package com.nexo_chain.modules.shipment_items.entity;

import com.nexo_chain.modules.lots.entity.LotEntity;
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
        name = "shipment_items",
        indexes = {
                @Index(name = "ix_si_lot", columnList = "lot_id"),
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_si_lot",
                        columnNames = {"shipment_id", "lot_id"}
                ),
                @UniqueConstraint(
                        name = "uq_si_id_shipment",
                        columnNames = {"id", "shipment_id"}
                )
        }
)
@Check(constraints = "quantity_dispatched > 0")
@Getter
@Setter
public class ShipmentItemEntity {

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
            name = "shipment_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_si_shipment")
    )
    private ShipmentEntity shipment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "lot_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_si_lot")
    )
    private LotEntity lot;

    @Column(name = "quantity_dispatched", nullable = false, precision = 18, scale = 4)
    private BigDecimal quantityDispatched;
}
