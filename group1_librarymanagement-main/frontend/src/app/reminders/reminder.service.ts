import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { ReminderCaseItem } from './reminder.model';

@Injectable({ providedIn: 'root' })
export class ReminderService {
    private readonly http = inject(HttpClient);
    private readonly baseUrl = '/api/reminders';

    // Lädt alle offenen Mahnfälle und überfälligen Ausleihen.
    listCases(): Observable<ReminderCaseItem[]> {
        return this.http.get<ReminderCaseItem[]>(this.baseUrl);
    }

    createReminder(borrowingId: number): Observable<ReminderCaseItem> {
        return this.http.post<ReminderCaseItem>(`${this.baseUrl}/${borrowingId}`, {});
    }

    markAsLost(borrowingId: number): Observable<ReminderCaseItem> {
        return this.http.put<ReminderCaseItem>(`${this.baseUrl}/${borrowingId}/loss`, {});
    }
}
