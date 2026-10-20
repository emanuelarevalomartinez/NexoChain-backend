package com.nexo_chain.modules.lots.lot_status_changes.entity;

import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.enums.LotStatus;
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
        name = "lot_status_changes",
        indexes = {
                @Index(name = "ix_lsc_lot", columnList = "lot_id, changed_at"),
        }
)
@Getter
@Setter
public class LotStatusChangeEntity {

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
            name = "lot_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_lsc_lot")
    )
    private LotEntity lot;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", nullable = false, length = 25)
    private LotStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 25)
    private LotStatus toStatus;

    @Column(name = "reason", nullable = false, columnDefinition = "TEXT")
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "changed_by",
            foreignKey = @ForeignKey(name = "fk_lsc_changed_by")
    )
    private UserEntity changedBy;

    @CreationTimestamp
    @Column(name = "changed_at", nullable = false, updatable = false)
    private LocalDateTime changedAt;
}
