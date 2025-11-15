import { CommonModule } from '@angular/common';
import {
    Component,
    EventEmitter,
    Input,
    OnChanges,
    Output,
    SimpleChanges,
    inject
} from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { MasterDataItem } from '../shared/master-data.model';
import { Publication, PublicationPayload } from './publication.model';

@Component({
    selector: 'app-publication-form',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule],
    templateUrl: './publication-form.component.html',
    styleUrls: ['./publication-form.component.css']
})
export class PublicationFormComponent implements OnChanges {
    private readonly formBuilder = inject(FormBuilder);

    @Input() initialValue: Publication | null = null;
    @Input() submitLabel = 'Speichern';
    @Input() pending = false;
    @Input() showDelete = false;
    @Input() types: MasterDataItem[] = [];
    @Input() tags: MasterDataItem[] = [];

    @Output() save = new EventEmitter<PublicationPayload>();
    @Output() delete = new EventEmitter<void>();

  readonly isbnPattern = /^([0-9\s-]{10}|[0-9\s-]{13})$/;

    readonly form = this.formBuilder.group({
        pubKey: ['', [Validators.required, Validators.minLength(3)]],
        title: ['', [Validators.required, Validators.minLength(3)]],
        authors: ['', [Validators.required]],
        publicationDate: [''],
        publisher: [''],
        typeId: [null as number | null, Validators.required],
        isbn: ['', [Validators.pattern(this.isbnPattern)]],
        stockCount: [1, [Validators.required, Validators.min(0)]],
        tagIds: [[] as number[]]
    });


    // Reagiert auf geänderte Eingaben und synchronisiert das Formular.
    ngOnChanges(changes: SimpleChanges): void {
        if (changes['initialValue']) {
            const value = this.initialValue;
            this.form.enable({ emitEvent: false });
            this.resetForm();
        }

        if (changes['pending']) {
            if (this.pending) {
                this.form.disable({ emitEvent: false });
            } else {
                this.form.enable({ emitEvent: false });
            }
        }
    }
    // Bereitet die Formulardaten für das Speichern auf.
    submit(): void {
        if (this.form.invalid) {
            this.form.markAllAsTouched();
            return;
        }

        const raw = this.form.getRawValue();
        const typeId = raw.typeId;
        const pubKey = raw.pubKey ?? '';
        const title = raw.title ?? '';
        const authors = raw.authors ?? '';
        const publisher = raw.publisher ?? '';
        const isbn = raw.isbn ?? '';
        const stockCount = raw.stockCount ?? 0;

        const payload: PublicationPayload = {
            pubKey: pubKey.trim(),
            title: title.trim(),
            authors: this.parseList(authors),
            publicationDate: raw.publicationDate ? raw.publicationDate : null,
            publisher: this.normalizeOptional(publisher),
            typeId: typeof typeId === 'number' ? typeId : Number(typeId),
            isbn: this.normalizeOptional(isbn),
            stockCount: Number(stockCount ?? 0),
            tagIds: (raw.tagIds ?? [])
                .map((value) => Number(value))
                .filter((value) => !Number.isNaN(value))
        };

        this.save.emit(payload);
    }

    // Befüllt das Formular mit dem aktuellen Initialwert.
    resetForm(): void {
        const value = this.initialValue;
        this.form.reset({
            pubKey: value?.pubKey ?? '',
            title: value?.title ?? '',
            authors: value ? value.authors.join(', ') : '',
            publicationDate: value?.publicationDate ?? '',
            publisher: value?.publisher ?? '',
            typeId: value?.type?.id ?? null,
            isbn: value?.isbn ?? '',
            stockCount: value?.stockCount ?? 1,
            tagIds: value ? value.tags.map((tag) => tag.id) : []
        });
    }

    // Reicht das Löschsignal weiter nach außen.
    triggerDelete(): void {
        this.delete.emit();
    }

    // Prüft, ob ein Feld gerade einen sichtbaren Fehler hat.
    hasError(controlName: keyof typeof this.form.controls): boolean {
        const control = this.form.controls[controlName];
        return control.invalid && (control.dirty || control.touched);
    }

    // Zerlegt Listenfelder anhand von Komma, Semikolon oder Zeilenumbruch.
    private parseList(value: string | null | undefined): string[] {
        if (!value) {
            return [];
        }
        return value
            .split(/[;,\n]/)
            .map((item) => item.trim())
            .filter((item) => item.length > 0);
    }

    // Kürzt optionale Eingaben und wandelt leere Strings in null.
    private normalizeOptional(value: string | null | undefined): string | null {
        if (!value) {
            return null;
        }
        const trimmed = value.trim();
        return trimmed.length > 0 ? trimmed : null;
    }
}