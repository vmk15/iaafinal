package de.nordakademie.iaa.library.web;

import java.time.LocalDate;
import java.util.List;

public record PublicationDto(
        Long id,
        String pubKey,
        String title,
        List<String> authors,
        LocalDate publicationDate,
        String publisher,
        MasterDataItemDto type,
        String isbn,
        List<MasterDataItemDto> tags,
        int stockCount) {
}
