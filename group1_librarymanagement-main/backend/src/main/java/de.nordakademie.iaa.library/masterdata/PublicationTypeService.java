package de.nordakademie.iaa.library.masterdata;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional
public class PublicationTypeService {

    private final PublicationTypeRepository repository;

    public PublicationTypeService(PublicationTypeRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    // Liefert alle Publikationstypen alphabetisch sortiert zurück.
    public List<PublicationType> findAll() {
        return repository.findAll().stream()
                .sorted((left, right) -> left.getName().compareToIgnoreCase(right.getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    // Sucht einen Publikationstyp anhand der ID.
    public PublicationType find(Long id) {
        return repository.findById(id).orElseThrow(() -> new PublicationTypeNotFoundException(id));
    }

    // Erstellt einen neuen Publikationstyp nach Validierung des Namens.
    public PublicationType create(String name) {
        validateName(name, null);
        PublicationType type = new PublicationType(name);
        return repository.save(type);
    }

    // Benennt einen bestehenden Publikationstyp um.
    public PublicationType update(Long id, String name) {
        PublicationType existing = repository.findById(id).orElseThrow(() -> new PublicationTypeNotFoundException(id));
        validateName(name, id);
        existing.rename(name);
        return repository.save(existing);
    }

    // Löscht einen Publikationstyp dauerhaft.
    public void delete(Long id) {
        PublicationType existing = repository.findById(id).orElseThrow(() -> new PublicationTypeNotFoundException(id));
        repository.delete(existing);
    }

    // Prüft, ob der Name gesetzt und noch nicht vergeben ist.
    private void validateName(String name, Long currentId) {
        if (!StringUtils.hasText(name)) {
            throw new PublicationTypeValidationException("Bitte einen Namen für den Publikationstyp angeben.");
        }
        repository.findByNameIgnoreCase(name).ifPresent(found -> {
            if (currentId == null || !found.getId().equals(currentId)) {
                throw new PublicationTypeValidationException("Dieser Publikationstyp existiert bereits.");
            }
        });
    }
}
