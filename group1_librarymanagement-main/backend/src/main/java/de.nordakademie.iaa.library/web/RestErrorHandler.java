package de.nordakademie.iaa.library.web;

import de.nordakademie.iaa.library.borrowing.BorrowingNotFoundException;
import de.nordakademie.iaa.library.borrowing.BorrowingValidationException;
import de.nordakademie.iaa.library.masterdata.*;
import de.nordakademie.iaa.library.publication.PublicationNotFoundException;
import de.nordakademie.iaa.library.publication.PublicationValidationException;
import de.nordakademie.iaa.library.reminder.ReminderValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class RestErrorHandler {

    // Mappt Validierungsfehler der Publikation auf HTTP 400.
    @ExceptionHandler(PublicationValidationException.class)
    public ResponseEntity<Map<String, String>> handlePublicationValidation(PublicationValidationException exception) {
        return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
    }

    // Fasst weitere Validierungsfehler der Stammdaten und Ausleihen zusammen.
    @ExceptionHandler({
            PublicationTypeValidationException.class,
            TagValidationException.class,
            BorrowerValidationException.class,
            BorrowingValidationException.class,
            ReminderValidationException.class })
    public ResponseEntity<Map<String, String>> handleValidation(RuntimeException exception) {
        return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
    }

    // Reagiert auf nicht gefundene Publikationen mit 404.
    @ExceptionHandler(PublicationNotFoundException.class)
    public ResponseEntity<Map<String, String>> handlePublicationNotFound(PublicationNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", exception.getMessage()));
    }

    // Mappt alle anderen NotFound-Ausnahmen auf 404.
    @ExceptionHandler({
            PublicationTypeNotFoundException.class,
            TagNotFoundException.class,
            BorrowerNotFoundException.class,
            BorrowingNotFoundException.class })
    public ResponseEntity<Map<String, String>> handleNotFound(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", exception.getMessage()));
    }

    // Liefert zusätzliche Felder für Bean-Validation-Fehler.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleMethodArgumentNotValid(MethodArgumentNotValidException exception) {
        Map<String, String> payload = new HashMap<>();
        payload.put("message", "Die gesendeten Daten waren unvollständig.");
        exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .ifPresent(error -> payload.put("field", error.getField()));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(payload);
    }
}
