import { BorrowerItem, MasterDataItem } from '../shared/master-data.model';

export interface ReminderCaseItem {
    borrowingId: number;
    publication: MasterDataItem;
    borrower: BorrowerItem;
    issueDate: string;
    dueDate: string;
    lastReminderDate: string | null;
    reminderCount: number;
    overdue: boolean;
    canCreateReminder: boolean;
    canMarkLoss: boolean;
    lost: boolean;
}
