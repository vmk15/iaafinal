package de.nordakademie.iaa.library.publication;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PublicationRepository extends JpaRepository<Publication, Long> {

    @Query("select count(p) > 0 from Publication p "
            + "where lower(p.pubKey) = lower(:pubKey)")
    boolean existsByPubKeyIgnoreCase(@Param("pubKey") String pubKey);

    @Query("select count(p) > 0 from Publication p "
            + "where lower(p.pubKey) = lower(:pubKey) and p.id <> :id")
    boolean existsByPubKeyIgnoreCaseAndIdNot(@Param("pubKey") String pubKey, @Param("id") Long id);

    @Query("select count(p) > 0 from Publication p "
            + "where lower(replace(replace(p.isbn, '-', ''), ' ', '')) = lower(:isbn)")
    boolean existsByNormalisedIsbn(@Param("isbn") String isbn);

    @Query("select count(p) > 0 from Publication p "
            + "where lower(replace(replace(p.isbn, '-', ''), ' ', '')) = lower(:isbn) and p.id <> :id")
    boolean existsByNormalisedIsbnAndIdNot(@Param("isbn") String isbn, @Param("id") Long id);

    Optional<Publication> findByPubKeyIgnoreCase(String pubKey);
}
