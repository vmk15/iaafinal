package de.nordakademie.iaa.library.borrowing;

import de.nordakademie.iaa.library.masterdata.Borrower;
import de.nordakademie.iaa.library.masterdata.BorrowerNotFoundException;
import de.nordakademie.iaa.library.masterdata.BorrowerRepository;
import de.nordakademie.iaa.library.publication.Publication;
import de.nordakademie.iaa.library.publication.PublicationNotFoundException;
import de.nordakademie.iaa.library.publication.PublicationRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class BorrowingService {

    private final BorrowingRepository borrowingRepository;
    private final PublicationRepository publicationRepository;
    private final BorrowerRepository borrowerRepository;

    public BorrowingService(
            BorrowingRepository borrowingRepository,
            PublicationRepository publicationRepository,
            BorrowerRepository borrowerRepository) {
        this.borrowingRepository = borrowingRepository;
        this.publicationRepository = publicationRepository;
        this.borrowerRepository = borrowerRepository;
    }

    @Transactional(readOnly = true)
    // Gibt gefilterte Ausleihen sortiert nach der gewünschten Spalte zurück.
    public List<Borrowing> findAll(Boolean activeOnly, String sortField, Sort.Direction direction) {
        List<Borrowing> base = Boolean.TRUE.equals(activeOnly) ? borrowingRepository.findAllActive() : borrowingRepository.findAll();
        Comparator<Borrowing> comparator = comparatorFor(sortField);
        if (direction == Sort.Direction.DESC) {
            comparator = comparator.reversed();
        }
        return base.stream().sorted(comparator).toList();
    }

    @Transactional(readOnly = true)
    // Sucht eine Ausleihe anhand der ID und wirft einen 404-Fehler falls nicht vorhanden.
    public Borrowing find(Long id) {
        return borrowingRepository.findById(id).orElseThrow(() -> new BorrowingNotFoundException(id));
    }

    // Legt eine neue Ausleihe an und prüft dabei Bestand, Ausleiher und Datum.
    public Borrowing create(Long publicationId, Long borrowerId, LocalDate issueDate) {
        if (issueDate == null) {
            throw new BorrowingValidationException("Bitte ein Ausgabedatum wählen.");
        }
        Publication publication = publicationRepository.findById(publicationId)
                .orElseThrow(() -> new PublicationNotFoundException(publicationId));
        Borrower borrower = borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new BorrowerNotFoundException(borrowerId));

        if (!publication.hasCopiesAvailable()) {
            throw new BorrowingValidationException("Kein Bestand");
        }

        publication.borrowCopy();
        Borrowing borrowing = new Borrowing(publication, borrower, issueDate);
        return borrowingRepository.save(borrowing);
    }

    // Markiert eine Ausleihe als zurückgegeben und bucht den Bestand wieder auf.
    public Borrowing markReturned(Long id) {
        Borrowing borrowing = borrowingRepository.findById(id).orElseThrow(() -> new BorrowingNotFoundException(id));
        if (borrowing.isLost()) {
            throw new BorrowingValidationException("Verlustfälle können nicht zurückgenommen werden.");
        }
        if (!borrowing.isReturned()) {
            borrowing.markReturned(LocalDate.now());
            borrowing.getPublication().returnCopy();
        }
        return borrowing;
    }

    // Baut den Comparator für die gewünschte Spalte.
    private Comparator<Borrowing> comparatorFor(String field) {
        String normalized = field == null ? "" : field.trim().toLowerCase();
        return switch (normalized) {
            case "returndate" -> Comparator.comparing(Borrowing::getReturnDate, Comparator.nullsLast(Comparator.naturalOrder()));
            case "borrower" -> Comparator.comparing(
                    borrowing -> borrowing.getBorrower().getLastName() + " " + borrowing.getBorrower().getFirstName(),
                    String.CASE_INSENSITIVE_ORDER);
            case "publication" -> Comparator.comparing(
                    borrowing -> borrowing.getPublication().getTitle(),
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            default -> Comparator.comparing(Borrowing::getIssueDate, Comparator.nullsLast(Comparator.naturalOrder()));
        };
    }
}
