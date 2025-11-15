import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { Subscription } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { Publication } from './publication.model';
import { PublicationService } from './publication.service';
import { MasterDataService } from '../shared/master-data.service';
import { MasterDataItem } from '../shared/master-data.model';

@Component({
    selector: 'app-publications-list-page',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule, RouterModule],
    templateUrl: './publications-list-page.component.html',
    styleUrls: ['../../styles.css']
})
export class PublicationsListPageComponent implements OnInit, OnDestroy {
    private readonly publicationService = inject(PublicationService);
    private readonly masterDataService = inject(MasterDataService);
    private readonly formBuilder = inject(FormBuilder);
    private fetchSubscription?: Subscription;

    readonly filterForm = this.formBuilder.group({
        query: [''],
        typeId: [null as number | null],
        tagIds: [[] as number[]]
    });


    publications: Publication[] = [];
    loading = false;
    errorMessage: string | null = null;
    page = 0;
    size = 10;
    totalPages = 0;
    totalElements = 0;
    publicationTypes: MasterDataItem[] = [];
    availableTags: MasterDataItem[] = [];
    sortColumn = 'title';
    sortDirection: 'asc' | 'desc' = 'asc';

    /* ===== Lifecycle ===== */

    ngOnInit(): void {
        this.loadMasterData();
        this.loadPage(0);
    }

    ngOnDestroy(): void {
        this.fetchSubscription?.unsubscribe();
    }

    /* ===== Filter & Pagination ===== */

    applyFilters(): void {
        this.loadPage(0);
    }

    resetFilters(): void {
        this.filterForm.reset({ query: '', typeId: null, tagIds: [] });
        this.loadPage(0);
    }

    goToPrevious(): void {
        if (this.page > 0) {
            this.loadPage(this.page - 1);
        }
    }

    goToNext(): void {
        if (this.page + 1 < this.totalPages) {
            this.loadPage(this.page + 1);
        }
    }

    // Hilfsfunktion für *ngFor.
    trackById(_: number, publication: Publication): number {
        return publication.id;
    }

    // Lädt eine Seite mit Publikationen basierend auf Filter, Sortierung und Pagination.
    private loadPage(page: number): void {
            const raw = this.filterForm.getRawValue();
            const query = (raw.query ?? '').trim();
            const typeId = raw.typeId ?? null;
            const tagIds = (raw.tagIds ?? []).map((value) => Number(value)).filter((value) => !Number.isNaN(value));

            this.loading = true;
        this.errorMessage = null;

        this.fetchSubscription?.unsubscribe();
        this.fetchSubscription = this.publicationService
            .searchPublications({
                query: query.length > 0 ? query : undefined,
                typeId: typeId ?? undefined,
                tagIds,
                page,
                size: this.size,
                sort: this.sortColumn,
                direction: this.sortDirection
            })
            .pipe(finalize(() => (this.loading = false)))
            .subscribe({
                next: (result) => {
                    this.publications = result.items;
                    this.page = result.page;
                    this.size = result.size;
                    this.totalElements = result.totalElements;
                    this.totalPages = Math.max(result.totalPages, result.totalElements > 0 ? 1 : 0);
                },
                error: (err) => {
                    console.warn('Laden des Katalogs fehlgeschlagen', err);
                    this.errorMessage = 'Publikationen konnten nicht geladen werden.';
                }
            });
    }

    /* ===== Sortierung ===== */

    // Schaltet die Sortierung für eine Spalte um und springt zur ersten Seite.
    toggleSort(column: string): void {
        if (this.sortColumn === column) {
            this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
        } else {
            this.sortColumn = column;
            this.sortDirection = 'asc';
        }
        this.loadPage(0);
    }

    // Liefert das Icon für den aktuellen Sortierstatus.
    getSortIcon(column: string): string {
        if (this.sortColumn !== column) {
            return '↕';
        }
        return this.sortDirection === 'asc' ? '↑' : '↓';
    }

    /* ===== Stammdaten (Typen & Tags) ===== */

    // Holt die auswählbaren Typen und Tags.
    private loadMasterData(): void {
        this.masterDataService.getPublicationTypes().subscribe({
            next: (types) => (this.publicationTypes = types),
            error: (err) => console.warn('Typen konnten nicht geladen werden', err)
        });
        this.masterDataService.getTags().subscribe({
            next: (tags) => (this.availableTags = tags),
            error: (err) => console.warn('Tags konnten nicht geladen werden', err)
        });
    }
}