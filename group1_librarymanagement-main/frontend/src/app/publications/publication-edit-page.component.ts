import { CommonModule } from '@angular/common';
import { Component, OnDestroy, inject } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Subscription } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { PublicationFormComponent } from './publication-form.component';
import { Publication, PublicationPayload } from './publication.model';
import { PublicationService } from './publication.service';
import { MasterDataService } from '../shared/master-data.service';
import { MasterDataItem } from '../shared/master-data.model';

/* Seite zum Bearbeiten einer Publikation. */
@Component({
    selector: 'app-publication-edit-page',
    standalone: true,
    imports: [CommonModule, PublicationFormComponent],
    templateUrl: './publication-edit-page.component.html',
    styleUrls: ['./publication-edit-page.component.css']
})
export class PublicationEditPageComponent implements OnDestroy {
    private readonly publicationService = inject(PublicationService);
    private readonly router = inject(Router);
    private readonly route = inject(ActivatedRoute);
    private readonly masterDataService = inject(MasterDataService);
    private readonly subscriptions = new Subscription();

    publication: Publication | null = null;
    loading = true;
    saving = false;
    deleting = false;
    errorMessage: string | null = null;
    deleteError: string | null = null;
    successMessage: string | null = null;
    types: MasterDataItem[] = [];
    tags: MasterDataItem[] = [];

    // Lädt Stammdaten und reagiert auf Router-Parameter.
    constructor() {
        this.loadMasterData();
        const sub = this.route.paramMap.subscribe((params) => {
            const id = Number(params.get('id'));
            if (Number.isNaN(id)) {
                this.router.navigate(['/publications']);
                return;
            }
            this.fetchPublication(id);
        });
        this.subscriptions.add(sub);
    }

    // Räumt Subscriptions beim Verlassen auf.
    ngOnDestroy(): void {
        this.subscriptions.unsubscribe();
    }

    // Speichert Änderungen an der Publikation.
    handleSave(payload: PublicationPayload): void {
        if (!this.publication) {
            return;
        }
        this.saving = true;
        this.errorMessage = null;
        this.successMessage = null;

        this.publicationService
            .updatePublication(this.publication.id, payload)
            .pipe(finalize(() => (this.saving = false)))
            .subscribe({
                next: (updated) => {
                    this.publication = updated;
                    this.successMessage = 'Änderungen gespeichert.';
                },
                error: (err) => {
                    console.warn('Aktualisierung fehlgeschlagen', err);
                    this.errorMessage = 'Publikation konnte nicht aktualisiert werden.';
                }
            });
    }

    // Löscht die aktuelle Publikation und wechselt zurück zur Übersicht.
    handleDelete(): void {
        if (!this.publication || this.deleting) {
            return;
        }
        this.deleteError = null;
        this.deleting = true;

        this.publicationService
            .deletePublication(this.publication.id)
            .pipe(finalize(() => (this.deleting = false)))
            .subscribe({
                next: () => {
                    this.router.navigate(['/publications']);
                },
                error: (err) => {
                    console.warn('Löschen fehlgeschlagen', err);
                    this.deleteError = 'Publikation konnte nicht gelöscht werden.';
                }
            });
    }


    // Lädt die Publikation anhand der ID.
    private fetchPublication(id: number): void {
        this.loading = true;
        this.errorMessage = null;
        this.successMessage = null;
        this.deleteError = null;

        const sub = this.publicationService
            .getPublication(id)
            .pipe(finalize(() => (this.loading = false)))
            .subscribe({
                next: (publication) => {
                    this.publication = publication;
                },
                error: (err) => {
                    console.warn('Publikation konnte nicht geladen werden', err);
                    this.errorMessage = 'Publikation wurde nicht gefunden.';
                    this.publication = null;
                }
            });

        this.subscriptions.add(sub);
    }

    // Lädt Typen und Schlagwörter für das Formular.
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