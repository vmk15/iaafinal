import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { Publication, PublicationFilter, PublicationPage, PublicationPayload } from './publication.model';

/* Zugriff auf Publikationsdaten */
@Injectable({ providedIn: 'root' })
export class PublicationService {
    private readonly http = inject(HttpClient);
    private readonly baseUrl = '/api/publications';


    // Durchsucht Publikationen anhand der Filterparameter.
    searchPublications(filter: PublicationFilter): Observable<PublicationPage> {
        let params = new HttpParams()
            .set('page', String(filter.page ?? 0))
            .set('size', String(filter.size ?? 10));

        if (filter.query) {
            params = params.set('q', filter.query);
        }

        if (typeof filter.typeId === 'number') {
            params = params.set('typeId', String(filter.typeId));
        }

        if (filter.tagIds && filter.tagIds.length > 0) {
            filter.tagIds.forEach((tagId) => {
                params = params.append('tags', String(tagId));
            });
        }
        if (filter.sort) {
            params = params.set('sort', filter.sort);
        }

        if (filter.direction) {
            params = params.set('direction', filter.direction);
        }


        return this.http.get<PublicationPage>(this.baseUrl, { params });
    }

 // Lädt eine einzelne Publikation.
         getPublication(id: number): Observable<Publication> {
            return this.http.get<Publication>(`${this.baseUrl}/${id}`);
    }

 // Legt eine neue Publikation an.
        createPublication(payload: PublicationPayload): Observable<Publication> {
            return this.http.post<Publication>(this.baseUrl, payload);
    }
 // Aktualisiert eine bestehende Publikation.
        updatePublication(id: number, payload: PublicationPayload): Observable<Publication> {
            return this.http.put<Publication>(`${this.baseUrl}/${id}`, payload);
    }
 // Löscht eine Publikation dauerhaft.
        deletePublication(id: number): Observable<void> {
            return this.http.delete<void>(`${this.baseUrl}/${id}`);
        }
}