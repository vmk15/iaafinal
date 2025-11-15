package de.nordakademie.iaa.library.masterdata;

public class TagNotFoundException extends RuntimeException {

    public TagNotFoundException(Long id) {
        super("Schlagwort mit der ID " + id + " wurde nicht gefunden.");
    }
}
