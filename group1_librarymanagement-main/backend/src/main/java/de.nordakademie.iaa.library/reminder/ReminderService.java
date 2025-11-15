package de.nordakademie.iaa.library.reminder;

import de.nordakademie.iaa.library.borrowing.Borrowing;
import de.nordakademie.iaa.library.borrowing.BorrowingNotFoundException;
import de.nordakademie.iaa.library.borrowing.BorrowingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class ReminderService {

    private final ReminderRepository reminderRepository;
    private final BorrowingRepository borrowingRepository;

    public ReminderService(ReminderRepository reminderRepository, BorrowingRepository borrowingRepository) {
        this.reminderRepository = reminderRepository;
        this.borrowingRepository = borrowingRepository;
    }

    @Transactional(readOnly = true)
    // Sammelt alle überfälligen Ausleihen für die Mahnübersicht.
    public List<ReminderCase> findOpenCases() {
        LocalDate today = LocalDate.now();
        return borrowingRepository.findAllActive().stream()
                .filter(borrowing -> borrowing.isOverdue(today))
                .map(borrowing -> toCase(borrowing, today))
                .sorted(Comparator.comparing(ReminderCase::dueDate))
                .toList();
    }

    // Erzeugt die nächste Mahnstufe für eine überfällige Ausleihe.
    public ReminderCase createReminder(Long borrowingId) {
        Borrowing borrowing = borrowingRepository.findById(borrowingId)
                .orElseThrow(() -> new BorrowingNotFoundException(borrowingId));
        LocalDate today = LocalDate.now();
        if (borrowing.isReturned() || borrowing.isLost()) {
            throw new ReminderValidationException("Ausleihe ist bereits abgeschlossen.");
        }
        if (!borrowing.isOverdue(today)) {
            throw new ReminderValidationException("Ausleihe ist noch nicht überfällig.");
        }
        List<Reminder> existing = reminderRepository.findByBorrowingIdOrderByLevelAsc(borrowingId);
        if (existing.size() >= ReminderConstants.MAX_REMINDER_LEVEL) {
            throw new ReminderValidationException("Maximale Mahnstufe erreicht.");
        }
        if (!existing.isEmpty()) {
            LocalDate lastDate = existing.get(existing.size() - 1).getDate();
            if (lastDate.plusDays(ReminderConstants.MIN_DAYS_BETWEEN_REMINDERS).isAfter(today)) {
                throw new ReminderValidationException("Mahnungen benötigen sieben Tage Abstand.");
            }
        }
        Reminder reminder = new Reminder(borrowing, existing.size() + 1, today);
        reminderRepository.save(reminder);
        return toCase(borrowing, today);
    }

    // Kennzeichnet die Ausleihe als Verlust nach drei Mahnungen.
    public ReminderCase markAsLost(Long borrowingId) {
        Borrowing borrowing = borrowingRepository.findById(borrowingId)
                .orElseThrow(() -> new BorrowingNotFoundException(borrowingId));
        if (borrowing.isLost()) {
            return toCase(borrowing, LocalDate.now());
        }
        List<Reminder> reminders = reminderRepository.findByBorrowingIdOrderByLevelAsc(borrowingId);
        if (reminders.size() != ReminderConstants.MAX_REMINDER_LEVEL) {
            throw new ReminderValidationException("Verlust ist erst nach drei Mahnungen erlaubt.");
        }
        borrowing.markLost(LocalDate.now());
        borrowing.getPublication().removeLostCopy();
        return toCase(borrowing, LocalDate.now());
    }

    // Setzt Domainobjekte in ein transportables Mahnmodell um.
    private ReminderCase toCase(Borrowing borrowing, LocalDate today) {
        List<Reminder> reminders = reminderRepository.findByBorrowingIdOrderByLevelAsc(borrowing.getId());
        boolean canCreateReminder = borrowing.isOverdue(today)
                && reminders.size() < ReminderConstants.MAX_REMINDER_LEVEL;
        if (!reminders.isEmpty()) {
            LocalDate lastDate = reminders.get(reminders.size() - 1).getDate();
            if (lastDate.plusDays(ReminderConstants.MIN_DAYS_BETWEEN_REMINDERS).isAfter(today)) {
                canCreateReminder = false;
            }
        }
        boolean canMarkLoss = reminders.size() == ReminderConstants.MAX_REMINDER_LEVEL && !borrowing.isLost();
        return new ReminderCase(
                borrowing,
                reminders,
                borrowing.getDueDate(),
                borrowing.isOverdue(today),
                canCreateReminder,
                canMarkLoss);
    }
}
