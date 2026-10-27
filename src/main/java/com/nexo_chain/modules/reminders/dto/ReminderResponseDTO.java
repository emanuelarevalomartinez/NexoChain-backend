package com.nexo_chain.modules.reminders.dto;

import com.nexo_chain.modules.reminders.entity.ReminderEntity;
import com.nexo_chain.modules.reminders.enums.ReminderPriority;
import com.nexo_chain.modules.reminders.enums.ReminderStatus;
import com.nexo_chain.modules.reminders.enums.ReminderType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ReminderResponseDTO(
        UUID id,
        UUID userId,
        UUID companyId,
        ReminderType reminderType,
        ReminderPriority priority,
        ReminderStatus status,
        String title,
        String message,
        String referenceType,
        UUID referenceId,
        LocalDate generatedFor,
        LocalDateTime readAt,
        LocalDateTime dismissedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static ReminderResponseDTO fromEntity(ReminderEntity reminder) {

        return new ReminderResponseDTO(
                reminder.getId(),
                reminder.getUser() != null ? reminder.getUser().getId() : null,
                reminder.getCompany() != null ? reminder.getCompany().getId() : null,
                reminder.getReminderType(),
                reminder.getPriority(),
                reminder.getStatus(),
                reminder.getTitle(),
                reminder.getMessage(),
                reminder.getReferenceType(),
                reminder.getReferenceId(),
                reminder.getGeneratedFor(),
                reminder.getReadAt(),
                reminder.getDismissedAt(),
                reminder.getCreatedAt(),
                reminder.getUpdatedAt()
        );
    }
}
