package com.nexo_chain.modules.reminders.dto;

import java.time.LocalDate;

public record ReminderGenerationResponseDTO(
        LocalDate generatedFor,
        int usersProcessed,
        int remindersGenerated,
        int remindersSkipped
) {
}
