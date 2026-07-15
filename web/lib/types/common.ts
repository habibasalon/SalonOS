export type UUID = string;
export type ISODateTime = string;
export type SyncState = "PENDING" | "IN_PROGRESS" | "SUCCESS" | "FAILED" | "CONFLICT";

export type MoneyMinor = {
  amountMinor: string;
  currency: "PKR" | "USD" | "EUR" | "GBP" | "INR";
};

export type AuditedRecord = {
  id: UUID;
  organizationId: string;
  branchId: UUID | string;
  createdAt: ISODateTime;
  updatedAt: ISODateTime;
  deletedAt?: ISODateTime | null;
  version: number;
  syncState?: SyncState;
};
