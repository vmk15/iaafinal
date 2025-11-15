package de.nordakademie.iaa.library.web;

import de.nordakademie.iaa.library.masterdata.PublicationType;
import de.nordakademie.iaa.library.masterdata.PublicationTypeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/types")
public class PublicationTypeController {

    private final PublicationTypeService publicationTypeService;

    public PublicationTypeController(PublicationTypeService publicationTypeService) {
        this.publicationTypeService = publicationTypeService;
    }

    // Listet alle Publikationstypen für die Stammdatenverwaltung.
    @GetMapping
    public List<MasterDataItemDto> findAll() {
        return publicationTypeService.findAll().stream().map(PublicationTypeController::toDto).toList();
    }

    // Erstellt einen neuen Publikationstyp.
    @PostMapping
    public ResponseEntity<MasterDataItemDto> create(@Valid @RequestBody MasterDataItemRequest request) {
        PublicationType type = publicationTypeService.create(request.name());
        MasterDataItemDto dto = toDto(type);
        return ResponseEntity.created(URI.create("/api/types/" + dto.id())).body(dto);
    }

    // Aktualisiert den Namen eines Publikationstyps.
    @PutMapping("/{id}")
    public MasterDataItemDto update(@PathVariable Long id, @Valid @RequestBody MasterDataItemRequest request) {
        PublicationType type = publicationTypeService.update(id, request.name());
        return toDto(type);
    }

    // Entfernt einen Publikationstyp vollständig.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        publicationTypeService.delete(id);
    }

    // Mappt den Typ auf das MasterData-DTO.
    private static MasterDataItemDto toDto(PublicationType type) {
        return new MasterDataItemDto(type.getId(), type.getName());
    }
}
