import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { BorrowingService } from './borrowing.service';
import { BorrowingPayload } from './borrowing.model';
import { MasterDataService } from '../shared/master-data.service';
import { BorrowerItem, MasterDataItem } from '../shared/master-data.model';
import { PublicationService } from '../publications/publication.service';

/* Seite zum Anlegen einer neuen Ausleihe. */
@Component({
    selector: 'app-borrowing-create-page',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule, RouterModule],
    templateUrl: './borrowing-create-page.component.html',
    styleUrls: ['./borrowing-create-page.component.css']
})
export class BorrowingCreatePageComponent implements OnInit {
    private readonly formBuilder = inject(FormBuilder);
    private readonly borrowingService = inject(BorrowingService);
    private readonly masterDataService = inject(MasterDataService);
    private readonly publicationService = inject(PublicationService);
    private readonly router = inject(Router);

    publications: MasterDataItem[] = [];
    borrowers: BorrowerItem[] = [];
    loading = false;
    errorMessage: string | null = null;

    readonly form = this.formBuilder.group({
        publicationId: [null as number | null, Validators.required],
        borrowerId: [null as number | null, Validators.required],
        issueDate: [this.today(), Validators.required]
    });

    // Lädt beim Start die benötigten Stammdaten.
    ngOnInit(): void {
        this.loadMasterData();
    }

    // Speichert eine neue Ausleihe, sobald das Formular valide ist.
    submit(): void {
        if (this.form.invalid) {
            this.form.markAllAsTouched();
            return;
        }

        const raw = this.form.getRawValue();
        const payload: BorrowingPayload = {
            publicationId: Number(raw.publicationId),
            borrowerId: Number(raw.borrowerId),
            issueDate: raw.issueDate as string
        };

        this.loading = true;
        this.errorMessage = null;

        this.borrowingService
            .createBorrowing(payload)
            .pipe(finalize(() => (this.loading = false)))
            .subscribe({
                next: () => this.router.navigate(['/borrowings']),
                error: (err) => {
                    console.warn('Anlegen der Ausleihe fehlgeschlagen', err);
                    if (err?.error?.message) {
                        this.errorMessage = err.error.message;
                    } else {
                        this.errorMessage = 'Ausleihe konnte nicht gespeichert werden.';
                    }
                }
            });
    }

    // Holt Ausleiher und Publikationen für die Auswahlfelder.
    private loadMasterData(): void {
        this.masterDataService.getBorrowers().subscribe({
            next: (borrowers) => (this.borrowers = borrowers),
            error: (err) => console.warn('Ausleiher konnten nicht geladen werden', err)
        });

        this.publicationService
            .searchPublications({ page: 0, size: 200 })
            .subscribe({
                next: (page) => {
                    this.publications = page.items
                        .filter((item) => item.stockCount > 0)
                        .map((item) => ({ id: item.id, name: `${item.title} (${item.stockCount} verfügbar)` }));
                },
                error: (err) => console.warn('Publikationen konnten nicht geladen werden', err)
            });
    }

    // Gibt das heutige Datum im ISO-Format zurück.
    private today(): string {
        return new Date().toISOString().split('T')[0];
    }
}
