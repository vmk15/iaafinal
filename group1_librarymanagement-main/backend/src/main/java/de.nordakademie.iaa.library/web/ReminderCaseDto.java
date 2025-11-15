package de.nordakademie.iaa.library.web;

import java.time.LocalDate;

public record ReminderCaseDto(
        Long borrowingId,
        MasterDataItemDto publication,
        BorrowerDto borrower,
        LocalDate issueDate,
        LocalDate dueDate,
        LocalDate lastReminderDate,
        int reminderCount,
        boolean overdue,
        boolean canCreateReminder,
        boolean canMarkLoss,
        boolean lost) {
}
