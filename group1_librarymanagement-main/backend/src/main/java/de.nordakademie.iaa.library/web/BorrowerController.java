package de.nordakademie.iaa.library.web;

import de.nordakademie.iaa.library.masterdata.Borrower;
import de.nordakademie.iaa.library.masterdata.BorrowerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/borrowers")
public class BorrowerController {

    private final BorrowerService borrowerService;

    public BorrowerController(BorrowerService borrowerService) {
        this.borrowerService = borrowerService;
    }

    // Gibt alle Ausleiher für die Stammdatenübersicht zurück.
    @GetMapping
    public List<BorrowerDto> findAll() {
        return borrowerService.findAll().stream().map(BorrowerController::toDto).toList();
    }

    // Legt einen neuen Ausleiher anhand der übermittelten Stammdaten an.
    @PostMapping
    public ResponseEntity<BorrowerDto> create(@Valid @RequestBody BorrowerRequest request) {
        Borrower borrower = borrowerService.create(request.firstName(), request.lastName(), request.matriculationNumber());
        BorrowerDto dto = toDto(borrower);
        return ResponseEntity.created(URI.create("/api/borrowers/" + dto.id())).body(dto);
    }

    // Aktualisiert einen Ausleiher mit den neuen Formulardaten.
    @PutMapping("/{id}")
    public BorrowerDto update(@PathVariable Long id, @Valid @RequestBody BorrowerRequest request) {
        Borrower borrower = borrowerService.update(id, request.firstName(), request.lastName(), request.matriculationNumber());
        return toDto(borrower);
    }

    // Löscht einen Ausleiher endgültig aus den Stammdaten.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        borrowerService.delete(id);
    }

    // Wandelt das Domain-Objekt in das DTO für das Frontend um.
    private static BorrowerDto toDto(Borrower borrower) {
        return new BorrowerDto(borrower.getId(), borrower.getFirstName(), borrower.getLastName(),
                borrower.getMatriculationNumber());
    }
}
