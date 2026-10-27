package com.nexo_chain.modules.reminders.dto;

import com.nexo_chain.modules.reminders.enums.ReminderPriority;
import com.nexo_chain.modules.reminders.enums.ReminderStatus;
import com.nexo_chain.modules.reminders.enums.ReminderType;

import java.time.LocalDate;
import java.util.UUID;

public record ReminderSearchParams(
        int page,
        int size,
        boolean ascending,
        UUID userId,
        UUID companyId,
        ReminderStatus status,
        ReminderType type,
        ReminderPriority priority,
        LocalDate from,
        LocalDate to
) {
}
