package com.nexo_chain.modules.reminders.service;

import com.nexo_chain.modules.reminders.dto.ReminderGenerationResponseDTO;
import com.nexo_chain.modules.reminders.dto.ReminderResponseDTO;
import com.nexo_chain.modules.reminders.dto.ReminderSearchParams;
import com.nexo_chain.shared.response.PageResponse;

import java.util.UUID;

public interface ReminderService {

    PageResponse<ReminderResponseDTO> findMyReminders(
            int page,
            int size,
            boolean ascending,
            com.nexo_chain.modules.reminders.enums.ReminderStatus status,
            com.nexo_chain.modules.reminders.enums.ReminderType type,
            com.nexo_chain.modules.reminders.enums.ReminderPriority priority,
            java.time.LocalDate from,
            java.time.LocalDate to
    );

    long countUnread();

    ReminderResponseDTO findReminderById(UUID id);

    void markAsRead(UUID id);

    void dismiss(UUID id);

    void markAllAsRead();

    PageResponse<ReminderResponseDTO> searchReminders(ReminderSearchParams params);

    ReminderGenerationResponseDTO generateReminders();
}
