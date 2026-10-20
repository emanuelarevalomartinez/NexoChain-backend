package com.nexo_chain.modules.boxes.entity;

import com.nexo_chain.modules.boxes.enums.BoxStatus;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "boxes",
        indexes = {
                @Index(name = "ix_boxes_company", columnList = "company_id, status"),
        }
)
@Getter
@Setter
public class BoxEntity {

    @Id
    @UuidGenerator
    @Column(
            name = "id",
            nullable = false,
            updatable = false,
            columnDefinition = "UUID DEFAULT gen_random_uuid()"
    )
    private UUID id;

    @Column(name = "box_code", nullable = false, unique = true, length = 100)
    private String boxCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "company_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_boxes_company")
    )
    private CompanyEntity company;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BoxStatus status;

    @Column(name = "qr_token", nullable = false, unique = true)
    private UUID qrToken;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
