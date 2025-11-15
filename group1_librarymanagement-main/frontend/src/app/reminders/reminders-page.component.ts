import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit, inject } from '@angular/core';
import { Subscription } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { ReminderCaseItem } from './reminder.model';
import { ReminderService } from './reminder.service';

/* Seite für das Mahnwesen.
   Lädt alle Mahnfälle und bietet Aktionen wie Mahnung erzeugen und Verlust markieren. */

@Component({
    selector: 'app-reminders-page',
    standalone: true,
    imports: [CommonModule],
    templateUrl: './reminders-page.component.html',
    styleUrls: ['./reminders-page.component.css']
})
export class RemindersPageComponent implements OnInit, OnDestroy {
    private readonly reminderService = inject(ReminderService);
    private readonly subscriptions = new Subscription();

    cases: ReminderCaseItem[] = [];
    loading = false;
    errorMessage: string | null = null;

    /* ===== Lifecycle ===== */

    // Lädt initial alle Mahnfälle.
    ngOnInit(): void {
        this.loadCases();
    }

    // Gibt Subscriptions frei.
    ngOnDestroy(): void {
        this.subscriptions.unsubscribe();
    }

    /* ===== Daten laden & Aktionen ===== */

    // Fordert vom Server die Liste der Mahnfälle an.
    loadCases(): void {
        this.loading = true;
        this.errorMessage = null;
        const sub = this.reminderService
            .listCases()
            .pipe(finalize(() => (this.loading = false)))
            .subscribe({
                next: (items) => {
                    this.cases = items;
                },
                error: (err) => {
                    console.warn('Mahnwesen konnte nicht geladen werden', err);
                    this.errorMessage = 'Mahnwesen konnte nicht geladen werden.';
                    this.cases = [];
                }
            });
        this.subscriptions.add(sub);
    }

    // Löst eine neue Mahnung aus sofern zulässig.
    createReminder(item: ReminderCaseItem): void {
        if (!item.canCreateReminder || this.loading) {
            return;
        }
        this.loading = true;
        const sub = this.reminderService
            .createReminder(item.borrowingId)
            .pipe(finalize(() => (this.loading = false)))
            .subscribe({
                next: (updated) => {
                    this.replaceCase(updated);
                },
                error: (err) => {
                    console.warn('Mahnung konnte nicht erzeugt werden', err);
                    this.errorMessage = 'Mahnung konnte nicht erzeugt werden.';
                }
            });
        this.subscriptions.add(sub);
    }

    // Markiert den Vorgang als Verlust.
    markAsLost(item: ReminderCaseItem): void {
        if (!item.canMarkLoss || this.loading) {
            return;
        }
        this.loading = true;
        const sub = this.reminderService
            .markAsLost(item.borrowingId)
            .pipe(finalize(() => (this.loading = false)))
            .subscribe({
                next: (updated) => {
                    if (updated.lost) {
                        this.removeCase(updated.borrowingId);
                    } else {
                        this.replaceCase(updated);
                    }
                },
                error: (err) => {
                    console.warn('Verlust konnte nicht gespeichert werden', err);
                    this.errorMessage = 'Verlust konnte nicht gespeichert werden.';
                }
            });
        this.subscriptions.add(sub);
    }

    /* ===== Anzeige & Template-Helfer ===== */

    // Liefert ein Label zum aktuellen Status.
    statusLabel(item: ReminderCaseItem): string {
        if (item.lost) {
            return 'Verlustfall';
        }
        if (item.reminderCount === 0) {
            return 'Keine Mahnung';
        }
        return `Mahnstufe ${item.reminderCount}`;
    }

    // Hilfsfunktion für ngFor.
    trackById(_: number, item: ReminderCaseItem): number {
        return item.borrowingId;
    }

    // Berechnet das Datum, ab dem eine neue Mahnung möglich ist.
    nextReminderDate(item: ReminderCaseItem): Date | null {
        if (!item.lastReminderDate) {
            return null;
        }
        const next = new Date(item.lastReminderDate);
        next.setDate(next.getDate() + 7);
        return next;
    }

    /* ===== Interne Update-Helfer ===== */

    // Aktualisiert einen vorhandenen Eintrag nach Serverantwort.
    private replaceCase(updated: ReminderCaseItem): void {
        this.cases = this.cases.map((current) =>
            current.borrowingId === updated.borrowingId ? updated : current
        );
    }

    // Entfernt gelöste Fälle aus der Tabelle.
    private removeCase(borrowingId: number): void {
        this.cases = this.cases.filter((current) => current.borrowingId !== borrowingId);
    }


}
