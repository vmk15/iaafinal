package de.nordakademie.iaa.library.masterdata;

public class PublicationTypeNotFoundException extends RuntimeException {

    public PublicationTypeNotFoundException(Long id) {
        super("Publikationstyp mit der ID " + id + " wurde nicht gefunden.");
    }
}
