package com.nexo_chain.modules.products.product_components.entity;

import com.nexo_chain.modules.products.entity.ProductEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "product_components",
        indexes = {
                @Index(name = "ix_pc_component", columnList = "component_product_id"),
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_pc_component",
                        columnNames = {"product_id", "component_product_id"}
                )
        }
)
@Getter
@Setter
public class ProductComponentEntity {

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
            foreignKey = @ForeignKey(name = "fk_pc_product")
    )
    private ProductEntity product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "component_product_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_pc_component_product")
    )
    private ProductEntity componentProduct;

    @Column(name = "quantity", nullable = false, precision = 18, scale = 4)
    private BigDecimal quantity;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
