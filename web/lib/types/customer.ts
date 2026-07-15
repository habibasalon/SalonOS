import type { AuditedRecord, ISODateTime, MoneyMinor, UUID } from "@/lib/types/common";

export type CustomerStatus = "Active" | "Inactive" | "Blocked" | "Deleted";

export type Customer = AuditedRecord & {
  firstName: string;
  lastName: string;
  phone?: string | null;
  email?: string | null;
  birthday?: ISODateTime | null;
  preferredStaffId?: UUID | null;
  loyaltyPoints: number;
  totalVisits: number;
  totalSpent: MoneyMinor;
  status: CustomerStatus;
};
