package com.nexo_chain.modules.reminders.scheduler;

import com.nexo_chain.modules.reminders.service.ReminderService;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class ReminderScheduler {

    private final ReminderService reminderService;

    @Scheduled(cron = "${app.reminders.cron:0 0 2 * * *}", zone = "${app.reminders.zone:America/Havana}")
    public void generateDailyReminders() {
        reminderService.generateReminders();
    }
}
