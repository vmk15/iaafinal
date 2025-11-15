package de.nordakademie.iaa.library.borrowing;

public class BorrowingNotFoundException extends RuntimeException {

    public BorrowingNotFoundException(Long id) {
        super("Ausleihvorgang mit der ID " + id + " wurde nicht gefunden.");
    }
}
