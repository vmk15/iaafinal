package de.nordakademie.iaa.library.masterdata;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional
public class BorrowerService {

    private final BorrowerRepository repository;

    public BorrowerService(BorrowerRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    // Liefert alle Ausleiher alphabetisch nach Nachnamen sortiert.
    public List<Borrower> findAll() {
        return repository.findAll().stream()
                .sorted((left, right) -> left.getLastName().compareToIgnoreCase(right.getLastName()))
                .toList();
    }

    @Transactional(readOnly = true)
    // Holt einen Ausleiher anhand der ID oder löst einen 404-Fehler aus.
    public Borrower find(Long id) {
        return repository.findById(id).orElseThrow(() -> new BorrowerNotFoundException(id));
    }

    // Legt einen neuen Ausleiher mit Validierung der Pflichtfelder an.
    public Borrower create(String firstName, String lastName, String matriculationNumber) {
        validate(firstName, lastName, matriculationNumber, null);
        Borrower borrower = new Borrower(firstName, lastName, matriculationNumber);
        return repository.save(borrower);
    }

    // Aktualisiert einen vorhandenen Ausleiher inklusive Prüfungen auf Duplikate.
    public Borrower update(Long id, String firstName, String lastName, String matriculationNumber) {
        Borrower existing = repository.findById(id).orElseThrow(() -> new BorrowerNotFoundException(id));
        validate(firstName, lastName, matriculationNumber, id);
        existing.update(firstName, lastName, matriculationNumber);
        return repository.save(existing);
    }

    // Entfernt einen Ausleiher endgültig aus dem System.
    public void delete(Long id) {
        Borrower existing = repository.findById(id).orElseThrow(() -> new BorrowerNotFoundException(id));
        repository.delete(existing);
    }

    // Prüft Eingaben auf Vollständigkeit, Format und eindeutige Matrikelnummer.
    private void validate(String firstName, String lastName, String matriculationNumber, Long currentId) {
        if (!StringUtils.hasText(firstName)) {
            throw new BorrowerValidationException("Bitte einen Vornamen angeben.");
        }
        if (!StringUtils.hasText(lastName)) {
            throw new BorrowerValidationException("Bitte einen Nachnamen angeben.");
        }
        if (!StringUtils.hasText(matriculationNumber)) {
            throw new BorrowerValidationException("Bitte eine Matrikelnummer angeben.");
        }
        if (!matriculationNumber.matches("\\d{6,8}")) {
            throw new BorrowerValidationException("Die Matrikelnummer muss 6 bis 8 Ziffern enthalten.");
        }
        repository.findByMatriculationNumberIgnoreCase(matriculationNumber).ifPresent(found -> {
            if (currentId == null || !found.getId().equals(currentId)) {
                throw new BorrowerValidationException("Diese Matrikelnummer ist bereits vergeben.");
            }
        });
    }
}
