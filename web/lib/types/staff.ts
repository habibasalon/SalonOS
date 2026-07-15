import type { AuditedRecord } from "@/lib/types/common";

export type StaffStatus = "ACTIVE" | "INACTIVE" | "SUSPENDED" | "ARCHIVED";

export type RoleType =
  | "OWNER"
  | "ADMIN"
  | "MANAGER"
  | "CASHIER"
  | "STAFF"
  | "RECEPTIONIST"
  | "BEAUTICIAN"
  | "ACCOUNTANT";

export type Permission =
  | "VIEW_DASHBOARD"
  | "VIEW_CUSTOMERS"
  | "MANAGE_CUSTOMERS"
  | "VIEW_APPOINTMENTS"
  | "MANAGE_APPOINTMENTS"
  | "CHECK_IN_APPOINTMENT"
  | "COMPLETE_APPOINTMENT"
  | "VIEW_CATALOG"
  | "MANAGE_CATALOG"
  | "VIEW_INVOICES"
  | "CREATE_INVOICE"
  | "VOID_INVOICE"
  | "VIEW_PAYMENTS"
  | "RECEIVE_PAYMENT"
  | "REFUND_PAYMENT"
  | "VIEW_RECEIPTS"
  | "PRINT_RECEIPT"
  | "VIEW_REPORTS"
  | "VIEW_CASH_DRAWER"
  | "OPEN_CASH_DRAWER"
  | "CLOSE_CASH_DRAWER"
  | "VIEW_STAFF"
  | "MANAGE_STAFF"
  | "MANAGE_ROLES"
  | "VIEW_SETTINGS"
  | "MANAGE_SETTINGS"
  | "RESOLVE_SYNC_CONFLICTS";

export type Role = AuditedRecord & {
  organizationId: string;
  branchId: string;
  name: string;
  description?: string | null;
  type: RoleType;
  isSystemRole: boolean;
  permissions: Permission[];
  status: StaffStatus;
  version: number;
};

export type StaffMember = AuditedRecord & {
  organizationId: string;
  branchId: string;
  employeeNumber: string;
  firstName: string;
  lastName: string;
  fullName: string;
  phone?: string | null;
  email?: string | null;
  roleId: string;
  status: StaffStatus;
  jobTitle?: string | null;
  specialties: string[];
  canTakeAppointments: boolean;
  canReceivePayments: boolean;
  commissionEligible: boolean;
  commissionRateBasisPoints?: number | null;
  hireDate?: string | null;
  terminationDate?: string | null;
  lastLoginAt?: string | null;
  version: number;
};
