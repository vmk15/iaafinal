package de.nordakademie.iaa.library.web;

import de.nordakademie.iaa.library.masterdata.Tag;
import de.nordakademie.iaa.library.masterdata.TagService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    // Liefert alle Schlagwörter für die Stammdatenliste.
    @GetMapping
    public List<MasterDataItemDto> findAll() {
        return tagService.findAll().stream().map(TagController::toDto).toList();
    }

    // Erstellt ein neues Schlagwort.
    @PostMapping
    public ResponseEntity<MasterDataItemDto> create(@Valid @RequestBody MasterDataItemRequest request) {
        Tag tag = tagService.create(request.name());
        MasterDataItemDto dto = toDto(tag);
        return ResponseEntity.created(URI.create("/api/tags/" + dto.id())).body(dto);
    }

    // Aktualisiert ein Schlagwort mit dem übermittelten Namen.
    @PutMapping("/{id}")
    public MasterDataItemDto update(@PathVariable Long id, @Valid @RequestBody MasterDataItemRequest request) {
        Tag tag = tagService.update(id, request.name());
        return toDto(tag);
    }

    // Entfernt ein Schlagwort vollständig.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        tagService.delete(id);
    }

    // Mappt ein Schlagwort auf das gemeinsame MasterData-DTO.
    private static MasterDataItemDto toDto(Tag tag) {
        return new MasterDataItemDto(tag.getId(), tag.getName());
    }
}
