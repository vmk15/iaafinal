package de.nordakademie.iaa.library.web;

import java.util.List;

public record PublicationPageDto(
        List<PublicationDto> items,
        int page,
        int size,
        long totalElements,
        int totalPages) {
}
