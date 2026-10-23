package com.nexo_chain.modules.shipments.entity;

import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.shipments.enums.ShipmentStatus;
import com.nexo_chain.modules.users.entity.UserEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "shipments",
        indexes = {
                @Index(name = "ix_shipments_origin", columnList = "origin_company_id, status"),
                @Index(name = "ix_shipments_previous", columnList = "previous_company_id"),
                @Index(name = "ix_shipments_destination", columnList = "destination_company_id, status"),
        }
)
@Check(constraints = "origin_company_id <> destination_company_id")
@Getter
@Setter
public class ShipmentEntity {

    @Id
    @UuidGenerator
    @Column(
            name = "id",
            nullable = false,
            updatable = false,
            columnDefinition = "UUID DEFAULT gen_random_uuid()"
    )
    private UUID id;

    @Column(name = "shipment_code", nullable = false, unique = true, length = 80)
    private String shipmentCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "origin_company_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_shipments_origin_company")
    )
    private CompanyEntity originCompany;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "previous_company_id",
            foreignKey = @ForeignKey(name = "fk_shipments_previous_company")
    )
    private CompanyEntity previousCompany;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "destination_company_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_shipments_destination_company")
    )
    private CompanyEntity destinationCompany;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "created_by",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_shipments_created_by")
    )
    private UserEntity createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "dispatched_by",
            foreignKey = @ForeignKey(name = "fk_shipments_dispatched_by")
    )
    private UserEntity dispatchedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 25)
    private ShipmentStatus status;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "dispatched_at")
    private LocalDateTime dispatchedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
