import type { AuditedRecord, ISODateTime, UUID } from "@/lib/types/common";

export type AppointmentStatus =
  | "DRAFT"
  | "SCHEDULED"
  | "CONFIRMED"
  | "CHECKED_IN"
  | "IN_SERVICE"
  | "WAITING_PAYMENT"
  | "COMPLETED"
  | "NO_SHOW"
  | "CANCELLED";

export type BookingSource = "WalkIn" | "Phone" | "WhatsApp" | "Instagram" | "Facebook" | "Website" | "Referral";

export type Appointment = AuditedRecord & {
  appointmentNumber: string;
  customerId: UUID;
  employeeId: UUID;
  appointmentDate: string;
  startTime: string;
  endTime: string;
  durationMinutes: number;
  status: AppointmentStatus;
  source: BookingSource;
  invoiceId?: UUID | null;
  checkedInAt?: ISODateTime | null;
  completedAt?: ISODateTime | null;
};
