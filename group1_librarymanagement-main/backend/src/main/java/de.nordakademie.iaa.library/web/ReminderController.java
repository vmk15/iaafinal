package de.nordakademie.iaa.library.web;

import de.nordakademie.iaa.library.borrowing.Borrowing;
import de.nordakademie.iaa.library.reminder.ReminderCase;
import de.nordakademie.iaa.library.reminder.ReminderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reminders")
public class ReminderController {

    private final ReminderService reminderService;

    public ReminderController(ReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @GetMapping
    // Liefert offene Mahnfälle sowie überfällige Ausleihen ohne Mahnung.
    public List<ReminderCaseDto> findAll() {
        return reminderService.findOpenCases().stream().map(ReminderController::toDto).toList();
    }

    @PostMapping("/{borrowingId}")
    // creates next reminder for an overdue borrowing
    public ReminderCaseDto createReminder(@PathVariable Long borrowingId) {
        ReminderCase reminderCase = reminderService.createReminder(borrowingId);
        return toDto(reminderCase);
    }

    @PutMapping("/{borrowingId}/loss")
    // marks borrowing as lost after 3 reminders
    public ReminderCaseDto markLoss(@PathVariable Long borrowingId) {
        ReminderCase reminderCase = reminderService.markAsLost(borrowingId);
        return toDto(reminderCase);
    }

    private static ReminderCaseDto toDto(ReminderCase reminderCase) {
        Borrowing borrowing = reminderCase.borrowing();
        var publicationDto = new MasterDataItemDto(
                borrowing.getPublication().getId(),
                borrowing.getPublication().getTitle());
        var borrower = borrowing.getBorrower();
        var borrowerDto = new BorrowerDto(
                borrower.getId(),
                borrower.getFirstName(),
                borrower.getLastName(),
                borrower.getMatriculationNumber());
        return new ReminderCaseDto(
                borrowing.getId(),
                publicationDto,
                borrowerDto,
                borrowing.getIssueDate(),
                reminderCase.dueDate(),
                reminderCase.lastReminderDate(),
                reminderCase.reminders().size(),
                reminderCase.overdue(),
                reminderCase.canCreateReminder(),
                reminderCase.canMarkLoss(),
                borrowing.isLost());
    }
}
