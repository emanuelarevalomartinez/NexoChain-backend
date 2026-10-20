package com.nexo_chain.modules.box_lots.entity;

import com.nexo_chain.modules.boxes.entity.BoxEntity;
import com.nexo_chain.modules.lots.entity.LotEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(
        name = "box_lots",
        indexes = {
                @Index(name = "ix_bl_lot", columnList = "lot_id"),
        }
)
@Getter
@Setter
public class BoxLotEntity {

    @EmbeddedId
    private BoxLotId id;

    @MapsId("boxId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "box_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_bl_box")
    )
    private BoxEntity box;

    @MapsId("lotId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "lot_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_bl_lot")
    )
    private LotEntity lot;

    @Column(name = "quantity", nullable = false, precision = 18, scale = 4)
    private BigDecimal quantity;
}
