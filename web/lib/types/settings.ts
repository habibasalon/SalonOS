import type { AuditedRecord, ISODateTime, UUID } from "@/lib/types/common";

export type BusinessStatus = "ACTIVE" | "INACTIVE" | "ARCHIVED";
export type BranchStatus = "ACTIVE" | "INACTIVE" | "ARCHIVED";
export type DeviceRole = "POS" | "RECEPTION" | "MANAGER" | "PRINTER_STATION" | "BACK_OFFICE";

export type BusinessProfile = AuditedRecord & {
  businessName: string;
  legalName?: string | null;
  ownerName?: string | null;
  phone?: string | null;
  alternatePhone?: string | null;
  email?: string | null;
  website?: string | null;
  addressLine1?: string | null;
  addressLine2?: string | null;
  city?: string | null;
  province?: string | null;
  country: string;
  postalCode?: string | null;
  taxRegistrationNumber?: string | null;
  logoUri?: string | null;
  brandColor?: string | null;
  status: BusinessStatus;
};

export type Branch = AuditedRecord & {
  branchCode: string;
  branchName: string;
  phone?: string | null;
  email?: string | null;
  addressLine1?: string | null;
  addressLine2?: string | null;
  city?: string | null;
  province?: string | null;
  country: string;
  postalCode?: string | null;
  timezone: string;
  currencyCode: string;
  isPrimary: boolean;
  status: BranchStatus;
};

export type BusinessHours = AuditedRecord & {
  branchId: UUID;
  dayOfWeek: "MONDAY" | "TUESDAY" | "WEDNESDAY" | "THURSDAY" | "FRIDAY" | "SATURDAY" | "SUNDAY";
  isOpen: boolean;
  openTime?: string | null;
  closeTime?: string | null;
  breakStartTime?: string | null;
  breakEndTime?: string | null;
};

export type ReceiptSettings = AuditedRecord & {
  branchId: UUID;
  showLogo: boolean;
  showBusinessName: boolean;
  showBranchAddress: boolean;
  showPhone: boolean;
  showTaxNumber: boolean;
  footerMessage?: string | null;
  thankYouMessage: string;
  showCustomerName: boolean;
  showStaffName: boolean;
  showAppointmentInfo: boolean;
  showPaymentBreakdown: boolean;
  showQrCode: boolean;
  googleReviewUrl?: string | null;
  whatsappNumber?: string | null;
  paperWidth: number;
  charactersPerLine: number;
  cutterEnabled: boolean;
  defaultCopies: number;
  templateName: string;
};

export type InvoiceSettings = AuditedRecord & {
  branchId: UUID;
  invoicePrefix: string;
  nextInvoiceSequence: number;
  showTaxBreakdown: boolean;
  allowDraftInvoices: boolean;
  allowVoidInvoices: boolean;
  requireCustomerForInvoice: boolean;
  defaultInvoiceNotes?: string | null;
};

export type AppointmentSettings = AuditedRecord & {
  branchId: UUID;
  slotDurationMinutes: number;
  defaultAppointmentDurationMinutes: number;
  allowWalkIns: boolean;
  allowPastAppointments: boolean;
  preventDoubleBooking: boolean;
  workingHoursEnforced: boolean;
  defaultReminderMinutes: number;
};

export type TaxSettings = AuditedRecord & {
  branchId: UUID;
  taxName: string;
  taxRateBasisPoints: number;
  taxInclusivePricing: boolean;
  taxEnabled: boolean;
};

export type DeviceSettings = AuditedRecord & {
  branchId: UUID;
  deviceId: string;
  deviceName: string;
  deviceRole: DeviceRole;
  printerProfileId?: string | null;
  isPrimaryPos: boolean;
};

export type BranchSettingsSnapshot = {
  capturedAt: ISODateTime;
  businessProfile?: BusinessProfile | null;
  branch?: Branch | null;
  businessHours: BusinessHours[];
  receiptSettings?: ReceiptSettings | null;
  invoiceSettings?: InvoiceSettings | null;
  appointmentSettings?: AppointmentSettings | null;
  taxSettings?: TaxSettings | null;
  deviceSettings?: DeviceSettings | null;
};
