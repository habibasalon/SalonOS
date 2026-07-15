export type NavItem = {
  href: string;
  label: string;
  description: string;
};

export const navItems: NavItem[] = [
  { href: "/dashboard", label: "Dashboard", description: "Owner summary" },
  { href: "/customers", label: "Customers", description: "Client overview" },
  { href: "/appointments", label: "Appointments", description: "Calendar visibility" },
  { href: "/invoices", label: "Invoices", description: "Billing status" },
  { href: "/payments", label: "Payments", description: "Receipts and tenders" },
  { href: "/inventory", label: "Inventory", description: "Catalog and stock" },
  { href: "/reports", label: "Reports", description: "Business reporting" },
  { href: "/staff", label: "Staff", description: "Team and permissions" },
  { href: "/branches", label: "Branches", description: "Locations" },
  { href: "/sync", label: "Sync", description: "Device health" },
  { href: "/settings", label: "Settings", description: "Business controls" }
];
