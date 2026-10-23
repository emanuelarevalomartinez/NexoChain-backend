package com.nexo_chain.modules.transformation_inputs.entity;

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
        name = "transformation_inputs",
        indexes = {
                @Index(name = "ix_ti_lot", columnList = "lot_id"),
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_ti_lot",
                        columnNames = {"transformation_id", "lot_id"}
                )
        }
)
@Check(constraints = "quantity_consumed > 0")
@Getter
@Setter
public class TransformationInputEntity {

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
            foreignKey = @ForeignKey(name = "fk_ti_transformation")
    )
    private TransformationEntity transformation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "lot_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_ti_lot")
    )
    private LotEntity lot;

    @Column(name = "quantity_consumed", nullable = false, precision = 18, scale = 4)
    private BigDecimal quantityConsumed;
}
