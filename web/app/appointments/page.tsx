import { PlaceholderCard } from "@/components/cards/placeholder-card";
import { DashboardShell } from "@/components/layout/dashboard-shell";
import { PageHeader } from "@/components/layout/page-header";
import { PlaceholderTable } from "@/components/tables/placeholder-table";

export default function AppointmentsPage() {
  return (
    <DashboardShell>
      <PageHeader eyebrow="Appointments" title="Calendar and list foundation" description="Date-filtered appointment visibility for owners and managers." />
      <div className="grid gap-4 lg:grid-cols-[320px_1fr]">
        <PlaceholderCard title="Date filter" description="Future day, week, staff, and branch filters will live here." />
        <PlaceholderTable columns={["Time", "Customer", "Service", "Staff", "Status"]} />
      </div>
    </DashboardShell>
  );
}
