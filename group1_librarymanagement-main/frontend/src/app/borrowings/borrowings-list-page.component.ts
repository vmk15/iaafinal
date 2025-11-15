import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit, inject } from '@angular/core';
import { RouterModule } from '@angular/router';
import { Subscription } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { BorrowingItem } from './borrowing.model';
import { BorrowingService } from './borrowing.service';

@Component({
    selector: 'app-borrowings-list-page',
    standalone: true,
    imports: [CommonModule, RouterModule],
    templateUrl: './borrowings-list-page.component.html',
    styleUrls: ['./borrowings-list-page.component.css']
})
export class BorrowingsListPageComponent implements OnInit, OnDestroy {
    private readonly borrowingService = inject(BorrowingService);
    private readonly subscriptions = new Subscription();

    borrowings: BorrowingItem[] = [];
    loading = false;
    errorMessage: string | null = null;
    activeOnly = true;
    sortColumn = 'issueDate';
    sortDirection: 'asc' | 'desc' = 'asc';

    // Lädt initial die gewünschte Liste der Ausleihen.
    ngOnInit(): void {
        this.loadBorrowings();
    }

    // Gibt alle offenen Subscriptions wieder frei.
    ngOnDestroy(): void {
        this.subscriptions.unsubscribe();
    }

    // Schaltet zwischen aktiven und allen Ausleihen um.
    toggleActiveOnly(): void {
        this.activeOnly = !this.activeOnly;
        this.loadBorrowings();
    }

    // Markiert eine Ausleihe als zurückgegeben.
    markReturned(borrowing: BorrowingItem): void {
        if (borrowing.returnDate || borrowing.lost) {
            return;
        }
        this.loading = true;
        const sub = this.borrowingService
            .markReturned(borrowing.id)
            .pipe(finalize(() => (this.loading = false)))
            .subscribe({
                next: (updated) => {
                    this.borrowings = this.borrowings.map((item) => (item.id === updated.id ? updated : item));
                },
                error: (err) => {
                    console.warn('Rückgabe fehlgeschlagen', err);
                    this.errorMessage = 'Rückgabe konnte nicht gespeichert werden.';
                }
            });
        this.subscriptions.add(sub);
    }

    // Optimiert ngFor indem nach der ID getrackt wird.
    trackById(_: number, borrowing: BorrowingItem): number {
        return borrowing.id;
    }

    // Lädt die Ausleihen vom Server und pflegt Statusmeldungen.
    private loadBorrowings(): void {
        this.loading = true;
        this.errorMessage = null;
        const sub = this.borrowingService
            .listBorrowings(this.activeOnly, this.sortColumn, this.sortDirection)
            .pipe(finalize(() => (this.loading = false)))
            .subscribe({
                next: (items) => {
                    this.borrowings = items;
                },
                error: (err) => {
                    console.warn('Ausleihen konnten nicht geladen werden', err);
                    this.errorMessage = 'Ausleihvorgänge konnten nicht geladen werden.';
                    this.borrowings = [];
                }
            });
        this.subscriptions.add(sub);
    }

    // Wechselt Sortierspalte oder Richtung und lädt erneut.
    toggleSort(column: string): void {
        if (this.sortColumn === column) {
            this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
        } else {
            this.sortColumn = column;
            this.sortDirection = 'asc';
        }
        this.loadBorrowings();
    }

    // Zeigt das passende Sortiericon für eine Spalte.
    getSortIcon(column: string): string {
        if (this.sortColumn !== column) {
            return '↕';
        }
        return this.sortDirection === 'asc' ? '↑' : '↓';
    }
}
