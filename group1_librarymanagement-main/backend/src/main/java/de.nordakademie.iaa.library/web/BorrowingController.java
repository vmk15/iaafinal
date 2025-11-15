package de.nordakademie.iaa.library.web;

import de.nordakademie.iaa.library.borrowing.Borrowing;
import de.nordakademie.iaa.library.borrowing.BorrowingService;
import de.nordakademie.iaa.library.masterdata.Borrower;
import de.nordakademie.iaa.library.publication.Publication;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/borrowings")
public class BorrowingController {

    private final BorrowingService borrowingService;
    private static final Logger LOG = LoggerFactory.getLogger(BorrowingController.class);

    public BorrowingController(BorrowingService borrowingService) {
        this.borrowingService = borrowingService;
    }

    // Listet alle Ausleihen, optional gefiltert auf aktive Vorgänge.
    @GetMapping
    public List<BorrowingDto> findAll(
            @RequestParam(name = "active", required = false) Boolean active,
            @RequestParam(name = "sort", defaultValue = "issueDate") String sort,
            @RequestParam(name = "direction", defaultValue = "asc") String direction) {
        long started = System.nanoTime();
        List<BorrowingDto> result = borrowingService
                .findAll(active, sort, parseDirection(direction))
                .stream()
                .map(BorrowingController::toDto)
                .toList();
        long duration = (System.nanoTime() - started) / 1_000_000;
        LOG.info("GET /api/borrowings took {} ms (active={}, sort={}, direction={})", duration, active, sort, direction);
        return result;
    }

    // Liefert eine einzelne Ausleihe für die Detailansicht.
    @GetMapping("/{id}")
    public BorrowingDto findOne(@PathVariable Long id) {
        Borrowing borrowing = borrowingService.find(id);
        return toDto(borrowing);
    }

    // Erstellt eine neue Ausleihe für die angegebene Publikation und den Ausleiher.
    @PostMapping
    public ResponseEntity<BorrowingDto> create(@Valid @RequestBody BorrowingRequest request) {
        Borrowing borrowing = borrowingService.create(request.publicationId(), request.borrowerId(), request.issueDate());
        BorrowingDto dto = toDto(borrowing);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(dto.id())
                .toUri();
        return ResponseEntity.created(location)
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto);
    }


    // Markiert die Ausleihe als zurückgegeben und gibt das Rückgabedatum zurück.
    @PutMapping("/{id}/return")
    public BorrowingDto markReturned(@PathVariable Long id) {
        Borrowing borrowing = borrowingService.markReturned(id);
        return toDto(borrowing);
    }

    // Übersetzt die Domain-Ausleihe in das DTO fürs Frontend.
    private static BorrowingDto toDto(Borrowing borrowing) {
        Publication publication = borrowing.getPublication();
        Borrower borrower = borrowing.getBorrower();
        MasterDataItemDto publicationDto = new MasterDataItemDto(publication.getId(), publication.getTitle());
        BorrowerDto borrowerDto = new BorrowerDto(
                borrower.getId(),
                borrower.getFirstName(),
                borrower.getLastName(),
                borrower.getMatriculationNumber());
        boolean overdue = borrowing.isOverdue(LocalDate.now());
        return new BorrowingDto(
                borrowing.getId(),
                publicationDto,
                borrowerDto,
                borrowing.getIssueDate(),
                borrowing.getDueDate(),
                borrowing.getReturnDate(),
                borrowing.isLost(),
                overdue);
    }

    // Fängt ungültige Richtungen ab und liefert ASC als Fallback.
    private static org.springframework.data.domain.Sort.Direction parseDirection(String direction) {
        try {
            return org.springframework.data.domain.Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException ex) {
            return org.springframework.data.domain.Sort.Direction.ASC;
        }
    }
}
