package com.nexo_chain.modules.pallet_boxes.entity;

import com.nexo_chain.modules.boxes.entity.BoxEntity;
import com.nexo_chain.modules.pallets.entity.PalletEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "pallet_boxes",
        indexes = {
                @Index(name = "ix_pb_pallet", columnList = "pallet_id"),
        }
)
@Getter
@Setter
public class PalletBoxEntity {

    @Id
    @Column(name = "box_id", nullable = false, updatable = false)
    private UUID boxId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "box_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_pb_box")
    )
    private BoxEntity box;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "pallet_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_pb_pallet")
    )
    private PalletEntity pallet;

    @CreationTimestamp
    @Column(name = "added_at", nullable = false, updatable = false)
    private LocalDateTime addedAt;
}
