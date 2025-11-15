package de.nordakademie.iaa.library.publication;

import de.nordakademie.iaa.library.masterdata.PublicationType;
import de.nordakademie.iaa.library.masterdata.PublicationTypeRepository;
import de.nordakademie.iaa.library.masterdata.Tag;
import de.nordakademie.iaa.library.masterdata.TagRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.regex.Pattern;

@Service
@Transactional
public class PublicationService {

    private final PublicationRepository repository;
    private final PublicationTypeRepository publicationTypeRepository;
    private final TagRepository tagRepository;
    private final Pattern isbnPattern = Pattern.compile("^(?:[0-9]{9}[0-9Xx]|[0-9]{13})$");

    public PublicationService(
            PublicationRepository repository,
            PublicationTypeRepository publicationTypeRepository,
            TagRepository tagRepository) {
        this.repository = repository;
        this.publicationTypeRepository = publicationTypeRepository;
        this.tagRepository = tagRepository;
    }

    @Transactional(readOnly = true)
    // Durchsucht Publikationen samt Sortierung und liefert eine Seite zurück.
    public Page<Publication> search(
            String query,
            Long typeId,
            List<Long> tagFilters,
            Pageable pageable,
            String sortField,
            Sort.Direction direction) {
        Pageable effectivePageable = ensurePageable(pageable);
        Comparator<Publication> comparator = comparatorFor(sortField);
        if (direction == Sort.Direction.DESC) {
            comparator = comparator.reversed();
        }
        List<Publication> sorted = repository.findAll().stream()
                .sorted(comparator)
                .toList();

        List<Publication> filtered = sorted.stream()
                .filter(publication -> matchesQuery(publication, query))
                .filter(publication -> matchesType(publication, typeId))
                .filter(publication -> matchesTags(publication, tagFilters))
                .toList();

        int total = filtered.size();
        int fromIndex = Math.min((int) effectivePageable.getOffset(), total);
        int toIndex = Math.min(fromIndex + effectivePageable.getPageSize(), total);
        List<Publication> pageContent = new ArrayList<>(filtered.subList(fromIndex, toIndex));

        return new PageImpl<>(pageContent, effectivePageable, total);
    }

    // Liefert den passenden Comparator für die Sortierspalte.
    private Comparator<Publication> comparatorFor(String field) {
        String normalized = field == null ? "" : field.trim().toLowerCase(Locale.GERMANY);
        return switch (normalized) {
            case "authors" -> Comparator.comparing(
                    publication -> String.join(", ", publication.getAuthors()),
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case "type" -> Comparator.comparing(
                    publication -> publication.getType() == null ? null : publication.getType().getName(),
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case "stockcount" -> Comparator.comparingInt(Publication::getStockCount);
            default -> Comparator.comparing(
                    Publication::getTitle,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
        };
    }

    @Transactional(readOnly = true)
    // Holt eine Publikation anhand ihrer ID.
    public Publication find(Long id) {
        return repository.findById(id).orElseThrow(() -> new PublicationNotFoundException(id));
    }

    // Legt eine neue Publikation auf Basis des Drafts an.
    public Publication create(PublicationDraft draft) {
        validate(draft, null);
        PublicationType type = publicationTypeRepository.findById(draft.typeId())
                .orElseThrow(() -> new PublicationValidationException("Der gewählte Publikationstyp existiert nicht."));
        List<Tag> tags = loadTags(draft.tagIds());
        Publication publication = Publication.fromDraft(draft, type, tags);
        return repository.save(publication);
    }

    // Aktualisiert eine bestehende Publikation mit den neuen Draft-Daten.
    public Publication update(Long id, PublicationDraft draft) {
        Publication existing = repository.findById(id).orElseThrow(() -> new PublicationNotFoundException(id));
        validate(draft, id);
        PublicationType type = publicationTypeRepository.findById(draft.typeId())
                .orElseThrow(() -> new PublicationValidationException("Der gewählte Publikationstyp existiert nicht."));
        List<Tag> tags = loadTags(draft.tagIds());
        existing.applyDraft(draft, type, tags);
        return repository.save(existing);
    }

    // Löscht eine Publikation endgültig aus dem Katalog.
    public void delete(Long id) {
        Publication existing = repository.findById(id).orElseThrow(() -> new PublicationNotFoundException(id));
        repository.delete(existing);
    }

    // Prüft Pflichtfelder, Typ, Schlagwörter und Identifikatoren des Drafts.
    private void validate(PublicationDraft draft, Long currentId) {
        if (!StringUtils.hasText(draft.pubKey())) {
            throw new PublicationValidationException("Bitte einen PubKey angeben.");
        }
        ensurePubKeyUnique(draft.pubKey(), currentId);

        if (!StringUtils.hasText(draft.title())) {
            throw new PublicationValidationException("Der Titel darf nicht leer sein.");
        }

        if (draft.authors().isEmpty()) {
            throw new PublicationValidationException("Mindestens ein Autor oder eine Autorin ist erforderlich.");
        }

        if (draft.stockCount() < 0) {
            throw new PublicationValidationException("Der Bestand darf nicht negativ sein.");
        }

        if (draft.typeId() == null) {
            throw new PublicationValidationException("Bitte einen Publikationstyp wählen.");
        }

        publicationTypeRepository.findById(draft.typeId())
                .orElseThrow(() -> new PublicationValidationException("Der ausgewählte Publikationstyp wurde nicht gefunden."));

        if (draft.isbn() != null) {
            ensureValidIsbn(draft.isbn());
            ensureIsbnUnique(draft.isbn(), currentId);
        }
    }

    // Stellt sicher, dass der PubKey nur einmal vergeben ist.
    private void ensurePubKeyUnique(String pubKey, Long currentId) {
        if (currentId == null) {
            if (repository.existsByPubKeyIgnoreCase(pubKey)) {
                throw new PublicationValidationException("Dieser PubKey ist bereits vergeben.");
            }
        } else if (repository.existsByPubKeyIgnoreCaseAndIdNot(pubKey, currentId)) {
            throw new PublicationValidationException("Dieser PubKey ist bereits vergeben.");
        }
    }

    // Verhindert doppelt verwendete ISBNs im Bestand.
    private void ensureIsbnUnique(String isbn, Long currentId) {
        String normalised = normaliseIsbn(isbn);
        if (currentId == null) {
            if (repository.existsByNormalisedIsbn(normalised)) {
                throw new PublicationValidationException("Diese ISBN ist bereits im Katalog vorhanden.");
            }
        } else if (repository.existsByNormalisedIsbnAndIdNot(normalised, currentId)) {
            throw new PublicationValidationException("Diese ISBN ist bereits im Katalog vorhanden.");
        }
    }

    // Prüft das ISBN-Format nach grundlegenden Regeln.
    private void ensureValidIsbn(String isbn) {
        String normalised = normaliseIsbn(isbn);
        if (!isbnPattern.matcher(normalised).matches()) {
            throw new PublicationValidationException("Die ISBN sieht ungültig aus.");
        }
    }

    // Entfernt Leerzeichen und Bindestriche aus der ISBN.
    private String normaliseIsbn(String isbn) {
        return isbn.replaceAll("[\\s-]+", "");
    }

    // Prüft, ob eine Publikation zur Suchanfrage passt.
    private boolean matchesQuery(Publication publication, String query) {
        if (!StringUtils.hasText(query)) {
            return true;
        }
        String normalisedQuery = query.trim().toLowerCase(Locale.GERMANY);
        return publication.getTitle().toLowerCase(Locale.GERMANY).contains(normalisedQuery)
                || publication.getPubKey().toLowerCase(Locale.GERMANY).contains(normalisedQuery)
                || publication.getAuthors().stream()
                .map(author -> author.toLowerCase(Locale.GERMANY))
                .anyMatch(author -> author.contains(normalisedQuery))
                || (publication.getPublisher() != null
                && publication.getPublisher().toLowerCase(Locale.GERMANY).contains(normalisedQuery))
                || (publication.getIsbn() != null
                && publication.getIsbn().toLowerCase(Locale.GERMANY).contains(normalisedQuery));
    }

    // Filtert nach dem gewünschten Publikationstyp.
    private boolean matchesType(Publication publication, Long typeId) {
        if (typeId == null) {
            return true;
        }
        PublicationType type = publication.getType();
        return type != null && typeId.equals(type.getId());
    }

    // Prüft, ob alle geforderten Schlagwörter gesetzt sind.
    private boolean matchesTags(Publication publication, List<Long> tagFilters) {
        if (tagFilters == null || tagFilters.isEmpty()) {
            return true;
        }
        Set<Long> requestedIds = tagFilters.stream().filter(id -> id != null && id > 0).collect(java.util.stream.Collectors.toSet());
        if (requestedIds.isEmpty()) {
            return true;
        }
        Set<Long> publicationTagIds = publication.getTags().stream()
                .map(Tag::getId)
                .filter(id -> id != null && id > 0)
                .collect(java.util.stream.Collectors.toSet());
        return publicationTagIds.containsAll(requestedIds);
    }

    // Sorgt für sinnvolle Standardwerte bei der Pagination.
    private Pageable ensurePageable(Pageable pageable) {
        if (pageable == null) {
            return PageRequest.of(0, 20);
        }
        int page = Math.max(0, pageable.getPageNumber());
        int size = Math.min(Math.max(1, pageable.getPageSize()), 50);
        return PageRequest.of(page, size, pageable.getSort());
    }

    // Lädt die gewählten Schlagwörter aus der Datenbank und prüft deren Existenz.
    private List<Tag> loadTags(List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return List.of();
        }
        List<Long> distinctIds = tagIds.stream()
                .filter(id -> id != null && id > 0)
                .distinct()
                .toList();
        List<Tag> tags = tagRepository.findAllById(distinctIds);
        if (tags.size() != distinctIds.size()) {
            throw new PublicationValidationException("Mindestens eines der ausgewählten Schlagwörter existiert nicht mehr.");
        }
        return tags;
    }
}
