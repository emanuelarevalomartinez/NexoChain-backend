package com.nexo_chain.modules.reminders.entity;

import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.reminders.enums.ReminderPriority;
import com.nexo_chain.modules.reminders.enums.ReminderStatus;
import com.nexo_chain.modules.reminders.enums.ReminderType;
import com.nexo_chain.modules.users.entity.UserEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "reminders",
        indexes = {
                @Index(name = "ix_reminders_user_status", columnList = "user_id, status"),
                @Index(name = "ix_reminders_company_status", columnList = "company_id, status"),
                @Index(name = "ix_reminders_generated_for", columnList = "generated_for")
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_reminders_user_dedup",
                        columnNames = {"user_id", "dedup_key"}
                )
        }
)
@Getter
@Setter
public class ReminderEntity {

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
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_reminders_user")
    )
    private UserEntity user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "company_id",
            foreignKey = @ForeignKey(name = "fk_reminders_company")
    )
    private CompanyEntity company;

    @Enumerated(EnumType.STRING)
    @Column(name = "reminder_type", nullable = false, length = 40)
    private ReminderType reminderType;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 20)
    private ReminderPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReminderStatus status;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "reference_type", length = 100)
    private String referenceType;

    @Column(name = "reference_id")
    private UUID referenceId;

    @Column(name = "generated_for", nullable = false)
    private LocalDate generatedFor;

    @Column(name = "dedup_key", nullable = false, length = 200)
    private String dedupKey;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @Column(name = "dismissed_at")
    private LocalDateTime dismissedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
