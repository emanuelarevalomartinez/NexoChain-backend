package com.nexo_chain.modules.products.entity;

import com.nexo_chain.modules.categories.entity.CategoryEntity;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.products.enums.UnitOfMeasure;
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
        name = "products",
        indexes = {
                @Index(name = "ix_products_name", columnList = "name"),
                @Index(name = "ix_products_company", columnList = "company_id"),
                @Index(name = "ix_products_category", columnList = "category_id"),
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_products_company_sku",
                        columnNames = {"company_id", "sku"}
                )
        }
)
@Getter
@Setter
public class ProductEntity {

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
            name = "company_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_products_company")
    )
    private CompanyEntity company;

    @Column(name = "sku", nullable = false, length = 80)
    private String sku;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "image_url", length = 500)
    private String imageFileName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "category_id",
            foreignKey = @ForeignKey(name = "fk_products_category")
    )
    private CategoryEntity category;

    @Enumerated(EnumType.STRING)
    @Column(name = "unit_of_measure", nullable = false, length = 20)
    private UnitOfMeasure unitOfMeasure;

    @Column(name = "active", nullable = false)
    private Boolean active;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}