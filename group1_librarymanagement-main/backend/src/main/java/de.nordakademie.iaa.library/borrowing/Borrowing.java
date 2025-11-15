package de.nordakademie.iaa.library.borrowing;

import de.nordakademie.iaa.library.masterdata.Borrower;
import de.nordakademie.iaa.library.publication.Publication;
import de.nordakademie.iaa.library.reminder.ReminderConstants;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "borrowings")
public class Borrowing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "publication_id")
    private Publication publication;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "borrower_id")
    private Borrower borrower;

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Column(name = "return_date")
    private LocalDate returnDate;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "lost", nullable = false)
    private boolean lost;

    @Column(name = "lost_date")
    private LocalDate lostDate;

    protected Borrowing() {
        // JPA
    }

    public Borrowing(Publication publication, Borrower borrower, LocalDate issueDate) {
        this.publication = Objects.requireNonNull(publication);
        this.borrower = Objects.requireNonNull(borrower);
        this.issueDate = Objects.requireNonNull(issueDate);
        this.dueDate = issueDate.plusDays(ReminderConstants.DEFAULT_LOAN_PERIOD_DAYS);
    }

    public Long getId() {
        return id;
    }

    public Publication getPublication() {
        return publication;
    }

    public Borrower getBorrower() {
        return borrower;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    // Liefert das berechnete Fälligkeitsdatum.
    public LocalDate getDueDate() {
        if (dueDate == null) {
            dueDate = issueDate.plusDays(ReminderConstants.DEFAULT_LOAN_PERIOD_DAYS);
        }
        return dueDate;
    }

    // Kennzeichnet, ob die Ausleihe als Verlust verbucht wurde.
    public boolean isLost() {
        return lost;
    }

    // Gibt das Datum der Verlustmarkierung zurück.
    public LocalDate getLostDate() {
        return lostDate;
    }

    // Prüft, ob die Ausleihe bereits zurückgegeben wurde.
    public boolean isReturned() {
        return returnDate != null;
    }

    // Prüft, ob die Ausleihe überfällig ist.
    public boolean isOverdue(LocalDate today) {
        if (isReturned() || isLost()) {
            return false;
        }
        return today.isAfter(getDueDate().plusDays(ReminderConstants.GRACE_PERIOD_DAYS));
    }

    // Setzt das Rückgabedatum, falls die Ausleihe noch offen ist.
    public void markReturned(LocalDate date) {
        if (!isReturned()) {
            this.returnDate = Objects.requireNonNull(date);
        }
    }

    // Markiert die Ausleihe als Verlustfall.
    public void markLost(LocalDate date) {
        if (!lost) {
            this.lost = true;
            this.lostDate = Objects.requireNonNull(date);
        }
    }
}
