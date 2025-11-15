package de.nordakademie.iaa.library.web;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record PublicationRequest(
        @NotBlank String pubKey,
        @NotBlank String title,
        @NotEmpty List<String> authors,
        LocalDate publicationDate,
        String publisher,
        @NotNull Long typeId,
        String isbn,
        List<Long> tagIds,
        @Min(0) int stockCount) {

    public PublicationRequest {
        authors = authors == null ? List.of() : authors;
        tagIds = tagIds == null ? List.of() : tagIds;
    }
}
