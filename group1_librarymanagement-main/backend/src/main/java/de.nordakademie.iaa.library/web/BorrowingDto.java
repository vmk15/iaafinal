package de.nordakademie.iaa.library.web;

import java.time.LocalDate;

public record BorrowingDto(
        Long id,
        MasterDataItemDto publication,
        BorrowerDto borrower,
        LocalDate issueDate,
        LocalDate dueDate,
        LocalDate returnDate,
        boolean lost,
        boolean overdue) {
}
