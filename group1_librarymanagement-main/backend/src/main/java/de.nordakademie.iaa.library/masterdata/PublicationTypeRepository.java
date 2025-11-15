package de.nordakademie.iaa.library.masterdata;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PublicationTypeRepository extends JpaRepository<PublicationType, Long> {

    Optional<PublicationType> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
