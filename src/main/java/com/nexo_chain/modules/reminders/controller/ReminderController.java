package com.nexo_chain.modules.reminders.controller;

import com.nexo_chain.modules.reminders.dto.ReminderGenerationResponseDTO;
import com.nexo_chain.modules.reminders.dto.ReminderResponseDTO;
import com.nexo_chain.modules.reminders.dto.ReminderSearchParams;
import com.nexo_chain.modules.reminders.enums.ReminderPriority;
import com.nexo_chain.modules.reminders.enums.ReminderStatus;
import com.nexo_chain.modules.reminders.enums.ReminderType;
import com.nexo_chain.modules.reminders.service.ReminderService;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/reminders")
@AllArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ReminderResponseDTO>>> findMyReminders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "false") boolean ascending,
            @RequestParam(required = false) ReminderStatus status,
            @RequestParam(required = false) ReminderType type,
            @RequestParam(required = false) ReminderPriority priority,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to
    ) {

        PageResponse<ReminderResponseDTO> reminders = reminderService.findMyReminders(
                page, size, ascending, status, type, priority, from, to
        );

        return ResponseHandler.generateResponse(HttpStatus.OK, null, reminders);
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> countUnread() {
        return ResponseHandler.generateResponse(HttpStatus.OK, null, reminderService.countUnread());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReminderResponseDTO>> findReminderById(@PathVariable UUID id) {
        return ResponseHandler.generateResponse(HttpStatus.OK, null, reminderService.findReminderById(id));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(@PathVariable UUID id) {
        reminderService.markAsRead(id);
        return ResponseHandler.generateResponse(HttpStatus.OK, "Reminder marked as read", null);
    }

    @PutMapping("/{id}/dismiss")
    public ResponseEntity<ApiResponse<Void>> dismiss(@PathVariable UUID id) {
        reminderService.dismiss(id);
        return ResponseHandler.generateResponse(HttpStatus.OK, "Reminder dismissed", null);
    }

    @PutMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead() {
        reminderService.markAllAsRead();
        return ResponseHandler.generateResponse(HttpStatus.OK, "All reminders marked as read", null);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<ReminderResponseDTO>>> searchReminders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "false") boolean ascending,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) UUID companyId,
            @RequestParam(required = false) ReminderStatus status,
            @RequestParam(required = false) ReminderType type,
            @RequestParam(required = false) ReminderPriority priority,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to
    ) {

        ReminderSearchParams params = new ReminderSearchParams(
                page, size, ascending, userId, companyId, status, type, priority, from, to
        );

        PageResponse<ReminderResponseDTO> reminders = reminderService.searchReminders(params);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, reminders);
    }

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<ReminderGenerationResponseDTO>> generateReminders() {
        ReminderGenerationResponseDTO result = reminderService.generateReminders();
        return ResponseHandler.generateResponse(HttpStatus.OK, "Reminders generated successfully", result);
    }
}
