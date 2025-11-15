package de.nordakademie.iaa.library.reminder;

import de.nordakademie.iaa.library.borrowing.Borrowing;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "reminders")
public class Reminder {

    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.CHAR)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "borrowing_id", nullable = false)
    private Borrowing borrowing;

    @Column(name = "level", nullable = false)
    private int level;

    @Column(name = "reminder_date", nullable = false)
    private LocalDate date;

    protected Reminder() {
        // JPA
    }

    public Reminder(Borrowing borrowing, int level, LocalDate date) {
        this.borrowing = Objects.requireNonNull(borrowing);
        this.level = level;
        this.date = Objects.requireNonNull(date);
    }

    public UUID getId() {
        return id;
    }

    public Borrowing getBorrowing() {
        return borrowing;
    }

    public int getLevel() {
        return level;
    }

    public LocalDate getDate() {
        return date;
    }
}
