package de.nordakademie.iaa.library.masterdata;

public class BorrowerNotFoundException extends RuntimeException {

    public BorrowerNotFoundException(Long id) {
        super("Ausleiher mit der ID " + id + " wurde nicht gefunden.");
    }
}
