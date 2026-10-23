package com.nexo_chain.modules.incidents.entity;

import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.incidents.enums.IncidentSeverity;
import com.nexo_chain.modules.incidents.enums.IncidentStatus;
import com.nexo_chain.modules.incidents.enums.IncidentType;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.receipts.entity.ReceiptEntity;
import com.nexo_chain.modules.shipments.entity.ShipmentEntity;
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
        name = "incidents",
        indexes = {
                @Index(name = "ix_inc_company", columnList = "company_id, status"),
                @Index(name = "ix_inc_lot", columnList = "lot_id"),
                @Index(name = "ix_inc_shipment", columnList = "shipment_id"),
                @Index(name = "ix_inc_type_sev", columnList = "incident_type, severity"),
        }
)
@Check(constraints = "lot_id IS NOT NULL OR shipment_id IS NOT NULL OR incident_type = 'OTHER'")
@Getter
@Setter
public class IncidentEntity {

    @Id
    @UuidGenerator
    @Column(
            name = "id",
            nullable = false,
            updatable = false,
            columnDefinition = "UUID DEFAULT gen_random_uuid()"
    )
    private UUID id;

    @Column(name = "incident_code", nullable = false, unique = true, length = 80)
    private String incidentCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "company_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_incidents_company")
    )
    private CompanyEntity company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "lot_id",
            foreignKey = @ForeignKey(name = "fk_incidents_lot")
    )
    private LotEntity lot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "shipment_id",
            foreignKey = @ForeignKey(name = "fk_incidents_shipment")
    )
    private ShipmentEntity shipment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "receipt_id",
            foreignKey = @ForeignKey(name = "fk_incidents_receipt")
    )
    private ReceiptEntity receipt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "reported_by",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_incidents_reported_by")
    )
    private UserEntity reportedBy;

    @Column(name = "is_automatic", nullable = false)
    private Boolean automatic;

    @Enumerated(EnumType.STRING)
    @Column(name = "incident_type", nullable = false, length = 40)
    private IncidentType incidentType;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 20)
    private IncidentSeverity severity;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private IncidentStatus status;

    @Column(name = "resolution", columnDefinition = "TEXT")
    private String resolution;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "resolved_by",
            foreignKey = @ForeignKey(name = "fk_incidents_resolved_by")
    )
    private UserEntity resolvedBy;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
