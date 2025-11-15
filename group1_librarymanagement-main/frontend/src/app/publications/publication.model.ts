import { MasterDataItem } from '../shared/master-data.model';

export interface Publication {
    id: number;
    pubKey: string;
    title: string;
    authors: string[];
    publicationDate: string | null;
    publisher: string | null;
    type: MasterDataItem | null;
    isbn: string | null;
    tags: MasterDataItem[];
    stockCount: number;
}

export interface PublicationPayload {
    pubKey: string;
    title: string;
    authors: string[];
    publicationDate: string | null;
    publisher: string | null;
    typeId: number;
    isbn: string | null;
    tagIds: number[];
    stockCount: number;
}

export interface PublicationPage {
    items: Publication[];
    page: number;
    size: number;
    totalElements: number;
    totalPages: number;
}

export interface PublicationFilter {
    query?: string;
    typeId?: number;
    tagIds?: number[];
    page?: number;
    size?: number;
    sort?: string;
    direction?: 'asc' | 'desc';
}
