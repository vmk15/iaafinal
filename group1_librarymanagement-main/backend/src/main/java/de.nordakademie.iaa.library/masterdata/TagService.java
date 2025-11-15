package de.nordakademie.iaa.library.masterdata;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional
public class TagService {

    private final TagRepository repository;

    public TagService(TagRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    // Gibt alle Schlagwörter alphabetisch sortiert zurück.
    public List<Tag> findAll() {
        return repository.findAll().stream()
                .sorted((left, right) -> left.getName().compareToIgnoreCase(right.getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    // Holt ein Schlagwort anhand der ID.
    public Tag find(Long id) {
        return repository.findById(id).orElseThrow(() -> new TagNotFoundException(id));
    }

    // Legt ein neues Schlagwort nach Validierung an.
    public Tag create(String name) {
        validateName(name, null);
        Tag tag = new Tag(name);
        return repository.save(tag);
    }

    // Benennt ein vorhandenes Schlagwort um.
    public Tag update(Long id, String name) {
        Tag existing = repository.findById(id).orElseThrow(() -> new TagNotFoundException(id));
        validateName(name, id);
        existing.rename(name);
        return repository.save(existing);
    }

    // Entfernt ein Schlagwort dauerhaft.
    public void delete(Long id) {
        Tag existing = repository.findById(id).orElseThrow(() -> new TagNotFoundException(id));
        repository.delete(existing);
    }

    // Prüft Name auf Pflichtfeld und Einzigartigkeit.
    private void validateName(String name, Long currentId) {
        if (!StringUtils.hasText(name)) {
            throw new TagValidationException("Bitte einen Namen für das Schlagwort angeben.");
        }
        repository.findByNameIgnoreCase(name).ifPresent(found -> {
            if (currentId == null || !found.getId().equals(currentId)) {
                throw new TagValidationException("Dieses Schlagwort existiert bereits.");
            }
        });
    }
}
