import { Routes } from '@angular/router';

import { BorrowingCreatePageComponent } from './borrowings/borrowing-create-page.component';
import { BorrowingsListPageComponent } from './borrowings/borrowings-list-page.component';
import { MasterDataPageComponent } from './master-data/master-data-page.component';
import { PublicationCreatePageComponent } from './publications/publication-create-page.component';
import { PublicationEditPageComponent } from './publications/publication-edit-page.component';
import { PublicationsListPageComponent } from './publications/publications-list-page.component';
import { RemindersPageComponent } from './reminders/reminders-page.component';

/* Zentrale Routing-Konfiguration */
export const appRoutes: Routes = [
    { path: '', pathMatch: 'full', redirectTo: 'reminders' },
    { path: 'publications', component: PublicationsListPageComponent },
    { path: 'publications/new', component: PublicationCreatePageComponent },
    { path: 'publications/:id', component: PublicationEditPageComponent },
    { path: 'borrowings', component: BorrowingsListPageComponent },
    { path: 'borrowings/new', component: BorrowingCreatePageComponent },
    { path: 'reminders', component: RemindersPageComponent },
    { path: 'master-data', component: MasterDataPageComponent },
    { path: '**', redirectTo: 'reminders' }
];