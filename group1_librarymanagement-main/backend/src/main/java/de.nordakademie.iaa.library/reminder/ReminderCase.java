package de.nordakademie.iaa.library.reminder;

import de.nordakademie.iaa.library.borrowing.Borrowing;

import java.time.LocalDate;
import java.util.List;

public record ReminderCase(
        Borrowing borrowing,
        List<Reminder> reminders,
        LocalDate dueDate,
        boolean overdue,
        boolean canCreateReminder,
        boolean canMarkLoss) {

    public LocalDate lastReminderDate() {
        if (reminders.isEmpty()) {
            return null;
        }
        return reminders.get(reminders.size() - 1).getDate();
    }
}
