import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BorrowerItem, MasterDataItem } from './master-data.model';

interface NamePayload {
    name: string;
}

interface BorrowerPayload {
    firstName: string;
    lastName: string;
    matriculationNumber: string;
}

/* ============================================================================
   MASTER DATA SERVICE
   Zweck:
   - Verwalten von Publikationstypen, Tags und Borrowern
   - Kommuniziert mit dem Backend unter /api/*
   - Dient als zentrale Datenquelle für Stammdaten-Komponenten
   ============================================================================ */

@Injectable({ providedIn: 'root' })
export class MasterDataService {
    private readonly http = inject(HttpClient);

    /* ===== Publikationstypen ===== */

    // Lädt alle Publikationstypen.
    getPublicationTypes(): Observable<MasterDataItem[]> {
        return this.http.get<MasterDataItem[]>('/api/types');
    }

    // Legt einen neuen Publikationstyp an.
    createPublicationType(name: string): Observable<MasterDataItem> {
        return this.http.post<MasterDataItem>('/api/types', this.buildNamePayload(name));
    }

    // Aktualisiert den Namen eines Publikationstyps.
    updatePublicationType(id: number, name: string): Observable<MasterDataItem> {
        return this.http.put<MasterDataItem>(`/api/types/${id}`, this.buildNamePayload(name));
    }

    // Löscht einen Publikationstyp.
    deletePublicationType(id: number): Observable<void> {
        return this.http.delete<void>(`/api/types/${id}`);
    }

    /* ===== Tags bzw. Schlagwörter ===== */

    // Lädt alle Schlagwörter.
    getTags(): Observable<MasterDataItem[]> {
        return this.http.get<MasterDataItem[]>('/api/tags');
    }

    // Legt ein neues Schlagwort an.
    createTag(name: string): Observable<MasterDataItem> {
        return this.http.post<MasterDataItem>('/api/tags', this.buildNamePayload(name));
    }

    // Aktualisiert ein Schlagwort.
    updateTag(id: number, name: string): Observable<MasterDataItem> {
        return this.http.put<MasterDataItem>(`/api/tags/${id}`, this.buildNamePayload(name));
    }

    // Löscht ein Schlagwort.
    deleteTag(id: number): Observable<void> {
        return this.http.delete<void>(`/api/tags/${id}`);
    }

    /* ===== Borrower (Ausleiher) ===== */

    // Lädt alle Ausleiher.
    getBorrowers(): Observable<BorrowerItem[]> {
        return this.http.get<BorrowerItem[]>('/api/borrowers');
    }

    // Legt einen neuen Ausleiher an.
    createBorrower(payload: BorrowerPayload): Observable<BorrowerItem> {
        return this.http.post<BorrowerItem>('/api/borrowers', payload);
    }

    // Aktualisiert einen Ausleiher.
    updateBorrower(id: number, payload: BorrowerPayload): Observable<BorrowerItem> {
        return this.http.put<BorrowerItem>(`/api/borrowers/${id}`, payload);
    }

    // Löscht einen Ausleiher.
    deleteBorrower(id: number): Observable<void> {
        return this.http.delete<void>(`/api/borrowers/${id}`);
    }

    /* ===== Helper ===== */

    // Entfernt überflüssige Leerzeichen aus dem Namen.
    private buildNamePayload(name: string): NamePayload {
        return { name: name.trim() };
    }
}
