package de.nordakademie.iaa.library.publication;

import de.nordakademie.iaa.library.masterdata.PublicationType;
import de.nordakademie.iaa.library.masterdata.Tag;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "publications")
public class Publication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pub_key", nullable = false, unique = true)
    private String pubKey;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 512)
    @Convert(converter = StringListAttributeConverter.class)
    private List<String> authors = new ArrayList<>();

    @Column(name = "publication_date")
    private LocalDate publicationDate;

    private String publisher;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "type_id", nullable = false)
    private PublicationType type;

    @Column(unique = true)
    private String isbn;

    @ManyToMany
    @JoinTable(
            name = "publication_tags",
            joinColumns = @JoinColumn(name = "publication_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private List<Tag> tags = new ArrayList<>();

    @Column(name = "stock_count", nullable = false)
    private int stockCount;

    protected Publication() {
        // JPA constructor
    }

    public static Publication fromDraft(PublicationDraft draft, PublicationType type, List<Tag> tags) {
        Publication publication = new Publication();
        publication.applyDraft(draft, type, tags);
        return publication;
    }

    public void applyDraft(PublicationDraft draft, PublicationType type, List<Tag> tags) {
        this.pubKey = sanitize(draft.pubKey());
        this.title = sanitize(draft.title());
        this.authors = new ArrayList<>(draft.authors());
        this.publicationDate = draft.publicationDate();
        this.publisher = sanitizeOptional(draft.publisher());
        this.type = type;
        this.isbn = sanitizeIsbn(draft.isbn());
        this.tags.clear();
        this.tags.addAll(tags);
        this.stockCount = Math.max(0, draft.stockCount());
    }

    public Long getId() {
        return id;
    }

    public String getPubKey() {
        return pubKey;
    }

    public String getTitle() {
        return title;
    }

    public List<String> getAuthors() {
        return Collections.unmodifiableList(authors);
    }

    public LocalDate getPublicationDate() {
        return publicationDate;
    }

    public String getPublisher() {
        return publisher;
    }

    public PublicationType getType() {
        return type;
    }

    public String getIsbn() {
        return isbn;
    }

    public List<Tag> getTags() {
        return Collections.unmodifiableList(tags);
    }

    public int getStockCount() {
        return stockCount;
    }

    public boolean hasCopiesAvailable() {
        return stockCount > 0;
    }

    public void borrowCopy() {
        if (stockCount > 0) {
            stockCount -= 1;
        }
    }

    public void returnCopy() {
        stockCount += 1;
    }

    // Reduziert den Bestand dauerhaft nach einem Verlust.
    public void removeLostCopy() {
        if (stockCount > 0) {
            stockCount -= 1;
        }
    }

    public String label() {
        return getTitle() + " – " + String.join(", ", authors);
    }

    private static String sanitize(String value) {
        return value == null ? "" : value.trim();
    }

    private static String sanitizeOptional(String value) {
        String cleaned = sanitize(value);
        return cleaned.isEmpty() ? null : cleaned;
    }

    private static String sanitizeIsbn(String value) {
        String cleaned = sanitizeOptional(value);
        if (cleaned == null) {
            return null;
        }
        return cleaned.replaceAll("[\\s-]+", "");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Publication other)) {
            return false;
        }
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
