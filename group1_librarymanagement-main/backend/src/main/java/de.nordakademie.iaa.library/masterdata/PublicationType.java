package de.nordakademie.iaa.library.masterdata;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "publication_types")
public class PublicationType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    protected PublicationType() {
        // JPA
    }

    public PublicationType(String name) {
        this.name = normalize(name);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    // Aktualisiert den Namen des Publikationstyps.
    public void rename(String name) {
        this.name = normalize(name);
    }

    // Entfernt unnötige Leerzeichen und ersetzt null durch einen leeren String.
    private static String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }
}
