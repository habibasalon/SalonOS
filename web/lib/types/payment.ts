import type { AuditedRecord, MoneyMinor, UUID } from "@/lib/types/common";

export type PaymentStatus = "PENDING" | "AUTHORIZED" | "CAPTURED" | "FAILED" | "REFUNDED" | "VOIDED";
export type PaymentMethod = "CASH" | "CARD" | "BANK_TRANSFER" | "JAZZCASH" | "EASYPAISA" | "GIFT_CARD" | "STORE_CREDIT" | "ADVANCE_BALANCE";

export type PaymentSplit = {
  id: UUID;
  paymentId: UUID;
  method: PaymentMethod;
  amount: MoneyMinor;
  referenceNumber?: string | null;
};

export type Payment = AuditedRecord & {
  paymentNumber: string;
  invoiceId?: UUID | null;
  customerId?: UUID | null;
  totalAmount: MoneyMinor;
  receivedAt: string;
  status: PaymentStatus;
  splits?: PaymentSplit[];
};

export type Refund = AuditedRecord & {
  refundNumber: string;
  invoiceId?: UUID | null;
  paymentId?: UUID | null;
  totalAmount: MoneyMinor;
  status: string;
  reason?: string | null;
};
