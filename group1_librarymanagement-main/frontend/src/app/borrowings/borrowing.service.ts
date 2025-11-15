import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BorrowingItem, BorrowingPayload } from './borrowing.model';

@Injectable({ providedIn: 'root' })
export class BorrowingService {
    private readonly http = inject(HttpClient);
    private readonly baseUrl = '/api/borrowings';

    // Lädt alle Ausleihvorgänge, mit optinalen Filtern und Sortierungen.
    listBorrowings(activeOnly: boolean, sort: string, direction: 'asc' | 'desc'): Observable<BorrowingItem[]> {
        let params = new HttpParams();
        if (activeOnly) {
            params = params.set('active', 'true');
        }
        params = params.set('sort', sort).set('direction', direction);
        return this.http.get<BorrowingItem[]>(this.baseUrl, { params });
    }

    // Holt eine einzelne Ausleihe per ID.
    getBorrowing(id: number): Observable<BorrowingItem> {
        return this.http.get<BorrowingItem>(`${this.baseUrl}/${id}`);
    }

    // Legt eine neue Ausleihe auf dem Server an.
    createBorrowing(payload: BorrowingPayload): Observable<BorrowingItem> {
        return this.http.post<BorrowingItem>(this.baseUrl, payload);
    }

    // Markiert eine Ausleihe als zurückgegeben.
    markReturned(id: number): Observable<BorrowingItem> {
        return this.http.put<BorrowingItem>(`${this.baseUrl}/${id}/return`, {});
    }
}
