import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { MasterDataService } from '../shared/master-data.service';
import { BorrowerItem, MasterDataItem } from '../shared/master-data.model';

@Component({
    selector: 'app-master-data-page',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule, FormsModule],
    templateUrl: './master-data-page.component.html',
    styleUrls: ['./master-data-page.component.css']
})
export class MasterDataPageComponent implements OnInit {
    private readonly formBuilder = inject(FormBuilder);
    private readonly masterDataService = inject(MasterDataService);

    types: MasterDataItem[] = [];
    tags: MasterDataItem[] = [];
    borrowers: BorrowerItem[] = [];
    typeSortDirection: 'asc' | 'desc' = 'asc';
    tagSortDirection: 'asc' | 'desc' = 'asc';
    borrowerSortColumn: 'name' | 'matriculationNumber' = 'name';
    borrowerSortDirection: 'asc' | 'desc' = 'asc';

    typeForm = this.formBuilder.group({ name: ['', Validators.required] });
    tagForm = this.formBuilder.group({ name: ['', Validators.required] });
    borrowerForm = this.formBuilder.group({
        firstName: ['', Validators.required],
        lastName: ['', Validators.required],
        matriculationNumber: ['', [Validators.required, Validators.pattern(/\d{6,8}/)]]
    });

    editingTypeId: number | null = null;
    editingTagId: number | null = null;
    editingBorrowerId: number | null = null;
    editTypeName = '';
    editTagName = '';
    editBorrower = {
        firstName: '',
        lastName: '',
        matriculationNumber: ''
    };

    // Lädt alle Stammdaten beim Öffnen der Seite.
    ngOnInit(): void {
        this.reloadAll();
    }

    // Fügt einen neuen Publikationstyp hinzu.
    addType(): void {
        if (this.typeForm.invalid) {
            this.typeForm.markAllAsTouched();
            return;
        }
        const name = this.typeForm.value.name?.trim() ?? '';
        if (!name) {
            return;
        }
        this.masterDataService.createPublicationType(name).subscribe({
            next: () => {
                this.typeForm.reset({ name: '' });
                this.loadTypes();
            }
        });
    }

    // Fügt ein neues Schlagwort hinzu.
    addTag(): void {
        if (this.tagForm.invalid) {
            this.tagForm.markAllAsTouched();
            return;
        }
        const name = this.tagForm.value.name?.trim() ?? '';
        if (!name) {
            return;
        }
        this.masterDataService.createTag(name).subscribe({
            next: () => {
                this.tagForm.reset({ name: '' });
                this.loadTags();
            }
        });
    }

    // Legt einen neuen Ausleiher an.
    addBorrower(): void {
        if (this.borrowerForm.invalid) {
            this.borrowerForm.markAllAsTouched();
            return;
        }
        const payload = {
            firstName: this.borrowerForm.value.firstName?.trim() ?? '',
            lastName: this.borrowerForm.value.lastName?.trim() ?? '',
            matriculationNumber: this.borrowerForm.value.matriculationNumber?.trim() ?? ''
        };
        if (!payload.firstName || !payload.lastName || !payload.matriculationNumber) {
            return;
        }
        this.masterDataService.createBorrower(payload).subscribe({
            next: () => {
                this.borrowerForm.reset({ firstName: '', lastName: '', matriculationNumber: '' });
                this.loadBorrowers();
            }
        });
    }

    // Startet den Bearbeitungsmodus für einen Publikationstyp.
    startEditType(item: MasterDataItem): void {
        this.editingTypeId = item.id;
        this.editTypeName = item.name;
    }

    // Speichert Änderungen an einem Publikationstyp.
    saveType(): void {
        if (this.editingTypeId == null || !this.editTypeName.trim()) {
            return;
        }
        this.masterDataService.updatePublicationType(this.editingTypeId, this.editTypeName).subscribe({
            next: () => {
                this.editingTypeId = null;
                this.editTypeName = '';
                this.loadTypes();
            }
        });
    }

    // Bricht das Bearbeiten eines Publikationstyps ab.
    cancelTypeEdit(): void {
        this.editingTypeId = null;
        this.editTypeName = '';
    }

    // Löscht einen Publikationstyp.
    deleteType(id: number): void {
        this.masterDataService.deletePublicationType(id).subscribe({
            next: () => this.loadTypes()
        });
    }

    // Startet den Bearbeitungsmodus für ein Schlagwort.
    startEditTag(item: MasterDataItem): void {
        this.editingTagId = item.id;
        this.editTagName = item.name;
    }

    // Speichert die Änderungen an einem Schlagwort.
    saveTag(): void {
        if (this.editingTagId == null || !this.editTagName.trim()) {
            return;
        }
        this.masterDataService.updateTag(this.editingTagId, this.editTagName).subscribe({
            next: () => {
                this.editingTagId = null;
                this.editTagName = '';
                this.loadTags();
            }
        });
    }

    // Bricht das Bearbeiten eines Schlagworts ab.
    cancelTagEdit(): void {
        this.editingTagId = null;
        this.editTagName = '';
    }

    // Löscht ein Schlagwort.
    deleteTag(id: number): void {
        this.masterDataService.deleteTag(id).subscribe({
            next: () => this.loadTags()
        });
    }

    // Startet den Bearbeitungsmodus für einen Ausleiher.
    startEditBorrower(item: BorrowerItem): void {
        this.editingBorrowerId = item.id;
        this.editBorrower = {
            firstName: item.firstName,
            lastName: item.lastName,
            matriculationNumber: item.matriculationNumber
        };
    }

    // Speichert Änderungen an einem Ausleiher.
    saveBorrower(): void {
        if (this.editingBorrowerId == null) {
            return;
        }
        if (!this.editBorrower.firstName.trim() || !this.editBorrower.lastName.trim()) {
            return;
        }
        this.masterDataService
            .updateBorrower(this.editingBorrowerId, {
                firstName: this.editBorrower.firstName.trim(),
                lastName: this.editBorrower.lastName.trim(),
                matriculationNumber: this.editBorrower.matriculationNumber.trim()
            })
            .subscribe({
                next: () => {
                    this.editingBorrowerId = null;
                    this.editBorrower = { firstName: '', lastName: '', matriculationNumber: '' };
                    this.loadBorrowers();
                }
            });
    }

    // Bricht das Bearbeiten eines Ausleihers ab.
    cancelBorrowerEdit(): void {
        this.editingBorrowerId = null;
        this.editBorrower = { firstName: '', lastName: '', matriculationNumber: '' };
    }

    // Löscht einen Ausleiher.
    deleteBorrower(id: number): void {
        this.masterDataService.deleteBorrower(id).subscribe({
            next: () => this.loadBorrowers()
        });
    }

    // Lädt alle drei Stammdatenbereiche neu.
    private reloadAll(): void {
        this.loadTypes();
        this.loadTags();
        this.loadBorrowers();
    }

    // Aktualisiert die Liste der Publikationstypen.
    private loadTypes(): void {
        this.masterDataService.getPublicationTypes().subscribe({
            next: (types) => {
                this.types = types;
                this.sortTypes();
            }
        });
    }

    // Aktualisiert die Liste der Schlagwörter.
    private loadTags(): void {
        this.masterDataService.getTags().subscribe({
            next: (tags) => {
                this.tags = tags;
                this.sortTags();
            }
        });
    }

    // Aktualisiert die Liste der Ausleiher.
    private loadBorrowers(): void {
        this.masterDataService.getBorrowers().subscribe({
            next: (borrowers) => {
                this.borrowers = borrowers;
                this.sortBorrowers();
            }
        });
    }

    // Wechselt die Sortierung der Typenliste.
    toggleTypeSort(): void {
        this.typeSortDirection = this.typeSortDirection === 'asc' ? 'desc' : 'asc';
        this.sortTypes();
    }

    // Wechselt die Sortierung der Schlagwortliste.
    toggleTagSort(): void {
        this.tagSortDirection = this.tagSortDirection === 'asc' ? 'desc' : 'asc';
        this.sortTags();
    }

    // Setzt Spalte und Richtung für Ausleiher:innen.
    toggleBorrowerSort(column: 'name' | 'matriculationNumber'): void {
        if (this.borrowerSortColumn === column) {
            this.borrowerSortDirection = this.borrowerSortDirection === 'asc' ? 'desc' : 'asc';
        } else {
            this.borrowerSortColumn = column;
            this.borrowerSortDirection = 'asc';
        }
        this.sortBorrowers();
    }

    // Liefert das Sortiersymbol für Typen.
    getTypeSortIcon(): string {
        return this.typeSortDirection === 'asc' ? '↑' : '↓';
    }

    // Liefert das Sortiersymbol für Tags.
    getTagSortIcon(): string {
        return this.tagSortDirection === 'asc' ? '↑' : '↓';
    }

    // Liefert das Sortiersymbol für Ausleiher:innen.
    getBorrowerSortIcon(column: 'name' | 'matriculationNumber'): string {
        if (this.borrowerSortColumn !== column) {
            return '↕';
        }
        return this.borrowerSortDirection === 'asc' ? '↑' : '↓';
    }

    // Sortiert die Typenliste nach aktueller Richtung.
    private sortTypes(): void {
        const factor = this.typeSortDirection === 'asc' ? 1 : -1;
        this.types = [...this.types].sort(
            (left, right) => left.name.localeCompare(right.name, 'de', { sensitivity: 'base' }) * factor
        );
    }

    // Sortiert die Tagliste nach aktueller Richtung.
    private sortTags(): void {
        const factor = this.tagSortDirection === 'asc' ? 1 : -1;
        this.tags = [...this.tags].sort(
            (left, right) => left.name.localeCompare(right.name, 'de', { sensitivity: 'base' }) * factor
        );
    }

    // Sortiert die Ausleiher:innenliste nach Spalte und Richtung.
    private sortBorrowers(): void {
        const factor = this.borrowerSortDirection === 'asc' ? 1 : -1;
        this.borrowers = [...this.borrowers].sort((left, right) => {
            if (this.borrowerSortColumn === 'matriculationNumber') {
                return left.matriculationNumber.localeCompare(right.matriculationNumber) * factor;
            }
            const leftLabel = `${left.lastName} ${left.firstName}`.trim();
            const rightLabel = `${right.lastName} ${right.firstName}`.trim();
            return leftLabel.localeCompare(rightLabel, 'de', { sensitivity: 'base' }) * factor;
        });
    }
}
