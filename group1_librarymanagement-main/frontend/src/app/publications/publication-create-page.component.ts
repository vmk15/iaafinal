import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { PublicationFormComponent } from './publication-form.component';
import { PublicationPayload } from './publication.model';
import { MasterDataItem } from '../shared/master-data.model';
import { PublicationService } from './publication.service';
import { MasterDataService } from '../shared/master-data.service';

/* Seite zum Anlegen einer neuen Publikation. */
@Component({
    selector: 'app-publication-create-page',
    standalone: true,
    imports: [CommonModule, PublicationFormComponent],
    templateUrl: './publication-create-page.component.html',
    styleUrls: ['./publication-create-page.component.css']
})
export class PublicationCreatePageComponent implements OnInit {
    private readonly publicationService = inject(PublicationService);
    private readonly router = inject(Router);
    private readonly masterDataService = inject(MasterDataService);

    saving = false;
    errorMessage: string | null = null;
    types: MasterDataItem[] = [];
    tags: MasterDataItem[] = [];


    // Lädt die Stammdaten für das Formular.
    ngOnInit(): void {
        this.loadMasterData();
    }

    // Speichert eine neue Publikation und navigiert zur Detailseite.
    handleSave(payload: PublicationPayload): void {
        this.errorMessage = null;
        this.saving = true;

        this.publicationService
            .createPublication(payload)
            .pipe(finalize(() => (this.saving = false)))
            .subscribe({
                next: (created) => {
                    // Erfolg
                    this.router.navigate(['/publications', created.id]);
                },
                error: (err) => {
                    // Fehler
                    console.warn('Anlegen der Publikation fehlgeschlagen', err);
                    this.errorMessage = 'Publikation konnte nicht gespeichert werden.';
                }
            });
    }

    // Holt Typen und Schlagwörter aus dem Backend.
    private loadMasterData(): void {
        this.masterDataService.getPublicationTypes().subscribe({
            next: (types) => (this.types = types),
            error: (err) => console.warn('Publikationstypen konnten nicht geladen werden', err)
        });
        this.masterDataService.getTags().subscribe({
            next: (tags) => (this.tags = tags),
            error: (err) => console.warn('Schlagwörter konnten nicht geladen werden', err)
        });
    }
}