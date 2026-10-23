package com.nexo_chain.modules.transformations.entity;

import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.transformations.enums.TransformationStatus;
import com.nexo_chain.modules.transformations.enums.TransformationType;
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
        name = "transformations",
        indexes = {
                @Index(name = "ix_tr_company", columnList = "company_id, performed_at"),
                @Index(name = "ix_tr_type", columnList = "transformation_type"),
        }
)
@Getter
@Setter
public class TransformationEntity {

    @Id
    @UuidGenerator
    @Column(
            name = "id",
            nullable = false,
            updatable = false,
            columnDefinition = "UUID DEFAULT gen_random_uuid()"
    )
    private UUID id;

    @Column(name = "transformation_code", nullable = false, unique = true, length = 80)
    private String transformationCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "company_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_tr_company")
    )
    private CompanyEntity company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "performed_by",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_tr_performed_by")
    )
    private UserEntity performedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "transformation_type", nullable = false, length = 30)
    private TransformationType transformationType;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TransformationStatus status;

    @Column(name = "performed_at", nullable = false)
    private LocalDateTime performedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
