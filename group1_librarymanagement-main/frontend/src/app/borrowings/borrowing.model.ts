import { BorrowerItem, MasterDataItem } from '../shared/master-data.model';

export interface BorrowingItem {
    id: number;
    publication: MasterDataItem;
    borrower: BorrowerItem;
    issueDate: string;
    dueDate: string;
    returnDate: string | null;
    lost: boolean;
    overdue: boolean;
}

export interface BorrowingPayload {
    publicationId: number;
    borrowerId: number;
    issueDate: string;
}
