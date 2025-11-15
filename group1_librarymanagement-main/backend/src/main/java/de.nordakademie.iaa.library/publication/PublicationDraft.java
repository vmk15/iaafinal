package de.nordakademie.iaa.library.publication;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public record PublicationDraft(
        String pubKey,
        String title,
        List<String> authors,
        LocalDate publicationDate,
        String publisher,
        Long typeId,
        String isbn,
        List<Long> tagIds,
        Integer stockCount) {

    public PublicationDraft {
        pubKey = sanitise(pubKey);
        title = sanitise(title);
        authors = normaliseList(authors);
        publicationDate = publicationDate;
        publisher = sanitiseOptional(publisher);
        typeId = typeId;
        isbn = sanitiseOptional(isbn);
        tagIds = tagIds == null
                ? List.of()
                : tagIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        stockCount = stockCount == null ? 0 : Math.max(0, stockCount);
    }

    private static String sanitise(String value) {
        return value == null ? "" : value.trim();
    }

    private static String sanitiseOptional(String value) {
        String cleaned = sanitise(value);
        return cleaned.isEmpty() ? null : cleaned;
    }

    private static List<String> normaliseList(List<String> values) {
        if (values == null || values.isEmpty()) {
            return List.of();
        }
        return values.stream()
                .map(PublicationDraft::sanitise)
                .filter(value -> !value.isEmpty())
                .distinct()
                .toList();
    }
}
