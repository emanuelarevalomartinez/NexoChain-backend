package com.nexo_chain.modules.transformation_outputs.entity;

import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.transformations.entity.TransformationEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
        name = "transformation_outputs",
        indexes = {
                @Index(name = "ix_to_transformation", columnList = "transformation_id"),
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_to_lot",
                        columnNames = {"lot_id"}
                )
        }
)
@Check(constraints = "quantity_produced > 0")
@Getter
@Setter
public class TransformationOutputEntity {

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
            name = "transformation_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_to_transformation")
    )
    private TransformationEntity transformation;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "lot_id",
            nullable = false,
            unique = true,
            foreignKey = @ForeignKey(name = "fk_to_lot")
    )
    private LotEntity lot;

    @Column(name = "quantity_produced", nullable = false, precision = 18, scale = 4)
    private BigDecimal quantityProduced;
}
