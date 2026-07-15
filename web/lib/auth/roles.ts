export type Role = "OWNER" | "ADMIN" | "MANAGER" | "CASHIER" | "STAFF";

export type Permission =
  | "view_dashboard"
  | "view_reports"
  | "manage_staff"
  | "manage_inventory"
  | "view_payments"
  | "manage_settings"
  | "resolve_sync_conflicts";

export const rolePermissions: Record<Role, Permission[]> = {
  OWNER: [
    "view_dashboard",
    "view_reports",
    "manage_staff",
    "manage_inventory",
    "view_payments",
    "manage_settings",
    "resolve_sync_conflicts"
  ],
  ADMIN: [
    "view_dashboard",
    "view_reports",
    "manage_staff",
    "manage_inventory",
    "view_payments",
    "manage_settings",
    "resolve_sync_conflicts"
  ],
  MANAGER: ["view_dashboard", "view_reports", "manage_inventory", "view_payments", "resolve_sync_conflicts"],
  CASHIER: ["view_dashboard", "view_payments"],
  STAFF: ["view_dashboard"]
};

export function hasPermission(role: Role, permission: Permission): boolean {
  return rolePermissions[role].includes(permission);
}
