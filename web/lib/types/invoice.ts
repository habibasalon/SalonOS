import type { AuditedRecord, MoneyMinor, UUID } from "@/lib/types/common";

export type InvoiceStatus = "DRAFT" | "PENDING_PAYMENT" | "PARTIALLY_PAID" | "PAID" | "VOID" | "REFUNDED" | "CANCELLED";
export type InvoiceItemType = "SERVICE" | "PRODUCT";

export type InvoiceItem = {
  id: UUID;
  invoiceId: UUID;
  type: InvoiceItemType;
  referenceId?: UUID | null;
  name: string;
  quantity: number;
  unitPrice: MoneyMinor;
  discount: MoneyMinor;
  tax: MoneyMinor;
  lineTotal: MoneyMinor;
  employeeId?: UUID | null;
};

export type Invoice = AuditedRecord & {
  invoiceNumber: string;
  customerId?: UUID | null;
  appointmentId?: UUID | null;
  employeeId: UUID;
  status: InvoiceStatus;
  subtotal: MoneyMinor;
  discountTotal: MoneyMinor;
  taxTotal: MoneyMinor;
  grandTotal: MoneyMinor;
  paidAmount: MoneyMinor;
  remainingAmount: MoneyMinor;
  items?: InvoiceItem[];
};
