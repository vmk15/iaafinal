package de.nordakademie.iaa.library.borrowing;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {

    @Query("""
            select b from Borrowing b
            join fetch b.publication
            join fetch b.borrower
            where b.returnDate is null and b.lost = false
            """)
    List<Borrowing> findAllActive();
}
