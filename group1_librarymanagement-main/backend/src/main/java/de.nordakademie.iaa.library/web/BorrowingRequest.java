package de.nordakademie.iaa.library.web;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record BorrowingRequest(
        @NotNull Long publicationId,
        @NotNull Long borrowerId,
        @NotNull LocalDate issueDate) {
}
