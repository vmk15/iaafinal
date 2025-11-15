package de.nordakademie.iaa.library.publication;

public class PublicationNotFoundException extends RuntimeException {

    public PublicationNotFoundException(Long id) {
        super("Publikation mit der ID " + id + " wurde nicht gefunden.");
    }
}
