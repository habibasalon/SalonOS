import { PlaceholderCard } from "@/components/cards/placeholder-card";
import { DashboardShell } from "@/components/layout/dashboard-shell";
import { PageHeader } from "@/components/layout/page-header";
import { PlaceholderTable } from "@/components/tables/placeholder-table";

export default function StaffPage() {
  return (
    <DashboardShell>
      <PageHeader eyebrow="Staff" title="Team and roles foundation" description="Prepared for staff profiles, role assignments, permissions, and performance summaries." />
      <div className="space-y-4">
        <PlaceholderCard title="Role and permission map" description="OWNER, ADMIN, MANAGER, CASHIER, and STAFF roles are typed in the web foundation." />
        <PlaceholderTable columns={["Name", "Role", "Branch", "Status", "Permissions"]} />
      </div>
    </DashboardShell>
  );
}
