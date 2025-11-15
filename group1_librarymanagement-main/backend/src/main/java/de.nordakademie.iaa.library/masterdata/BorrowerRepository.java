package de.nordakademie.iaa.library.masterdata;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BorrowerRepository extends JpaRepository<Borrower, Long> {

    Optional<Borrower> findByMatriculationNumberIgnoreCase(String matriculationNumber);

    boolean existsByMatriculationNumberIgnoreCaseAndIdNot(String matriculationNumber, Long id);
}
