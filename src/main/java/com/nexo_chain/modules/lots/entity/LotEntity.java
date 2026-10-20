package com.nexo_chain.modules.lots.entity;

import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.lots.enums.LotQuality;
import com.nexo_chain.modules.lots.enums.LotStatus;
import com.nexo_chain.modules.products.entity.ProductEntity;
import com.nexo_chain.modules.users.entity.UserEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "lots",
        indexes = {
                @Index(name = "ix_lots_product", columnList = "product_id"),
                @Index(name = "ix_lots_origin", columnList = "origin_company_id"),
                @Index(name = "ix_lots_previous", columnList = "previous_company_id"),
                @Index(name = "ix_lots_status", columnList = "status"),
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_lots_origin_code",
                        columnNames = {"origin_company_id", "lot_code"}
                )
        }
)
@Getter
@Setter
public class LotEntity {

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
            name = "product_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_lots_product")
    )
    private ProductEntity product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "origin_company_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_lots_origin_company")
    )
    private CompanyEntity originCompany;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "previous_company_id",
            foreignKey = @ForeignKey(name = "fk_lots_previous_company")
    )
    private CompanyEntity previousCompany;

    @Column(name = "lot_code", nullable = false, length = 100)
    private String lotCode;

    @Column(name = "qr_token", nullable = false, unique = true)
    private UUID qrToken;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 25)
    private LotStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "quality", nullable = false, length = 30)
    private LotQuality quality;

    @Column(name = "image_url", length = 500)
    private String imageFileName;

    @Column(name = "initial_quantity", nullable = false, precision = 18, scale = 4)
    private BigDecimal initialQuantity;

    @Column(name = "manufacture_date")
    private LocalDate manufactureDate;

    @Column(name = "expiration_date")
    private LocalDate expirationDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "created_by",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_lots_created_by")
    )
    private UserEntity createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
