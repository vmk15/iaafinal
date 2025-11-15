package de.nordakademie.iaa.library.web;

import de.nordakademie.iaa.library.masterdata.Tag;
import de.nordakademie.iaa.library.publication.Publication;
import de.nordakademie.iaa.library.publication.PublicationDraft;
import de.nordakademie.iaa.library.publication.PublicationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/publications")
public class PublicationController {

    private final PublicationService publicationService;

    public PublicationController(PublicationService publicationService) {
        this.publicationService = publicationService;
    }

    // Liefert paginierte Publikationen mit optionalen Filtern.
    @GetMapping
    public PublicationPageDto findAll(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(name = "typeId", required = false) Long typeId,
            @RequestParam(name = "tags", required = false) List<Long> tags,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size,
            @RequestParam(name = "sort", defaultValue = "title") String sort,
            @RequestParam(name = "direction", defaultValue = "asc") String direction) {
        int sanitizedPage = Math.max(0, page);
        int sanitizedSize = size <= 0 ? 20 : Math.min(size, 50);
        Page<Publication> result = publicationService.search(
                query,
                typeId,
                tags,
                PageRequest.of(sanitizedPage, sanitizedSize),
                sort,
                parseDirection(direction));
        return new PublicationPageDto(
                result.stream().map(PublicationController::toDto).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages());
    }

    // Lädt eine einzelne Publikation für Detail- oder Bearbeitungsansichten.
    @GetMapping("/{id}")
    public PublicationDto findOne(@PathVariable Long id) {
        Publication publication = publicationService.find(id);
        return toDto(publication);
    }

    // Erstellt eine neue Publikation aus dem Request-Datensatz.
    @PostMapping
    public ResponseEntity<PublicationDto> create(@Valid @RequestBody PublicationRequest request) {
        Publication publication = publicationService.create(toDraft(request));
        PublicationDto dto = toDto(publication);
        return ResponseEntity
                .created(URI.create("/api/publications/" + dto.id()))
                .body(dto);
    }

    // Aktualisiert eine bestehende Publikation mit neuen Formularwerten.
    @PutMapping("/{id}")
    public PublicationDto update(@PathVariable Long id, @Valid @RequestBody PublicationRequest request) {
        Publication publication = publicationService.update(id, toDraft(request));
        return toDto(publication);
    }

    // Löscht eine Publikation endgültig.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        publicationService.delete(id);
    }

    // Baut aus dem Request das Draft-Objekt für den Service.
    private static PublicationDraft toDraft(PublicationRequest request) {
        return new PublicationDraft(
                request.pubKey(),
                request.title(),
                request.authors(),
                request.publicationDate(),
                request.publisher(),
                request.typeId(),
                request.isbn(),
                request.tagIds(),
                request.stockCount());
    }

    // Überträgt eine Publikation ins DTO für das Frontend.
    private static PublicationDto toDto(Publication publication) {
        MasterDataItemDto typeDto = new MasterDataItemDto(publication.getType().getId(), publication.getType().getName());
        List<MasterDataItemDto> tagDtos = publication.getTags().stream()
                .map(PublicationController::toDto)
                .collect(Collectors.toList());
        return new PublicationDto(
                publication.getId(),
                publication.getPubKey(),
                publication.getTitle(),
                publication.getAuthors(),
                publication.getPublicationDate(),
                publication.getPublisher(),
                typeDto,
                publication.getIsbn(),
                tagDtos,
                publication.getStockCount());
    }

    // Hilfsmethode für die DTO-Abbildung einzelner Tags.
    private static MasterDataItemDto toDto(Tag tag) {
        return new MasterDataItemDto(tag.getId(), tag.getName());
    }

    // Wandelt unklare Sortierrichtungen in einen Standardwert um.
    private static org.springframework.data.domain.Sort.Direction parseDirection(String direction) {
        try {
            return org.springframework.data.domain.Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException ex) {
            return org.springframework.data.domain.Sort.Direction.ASC;
        }
    }
}
