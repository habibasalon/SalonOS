import { PlaceholderCard } from "@/components/cards/placeholder-card";
import { DashboardShell } from "@/components/layout/dashboard-shell";
import { PageHeader } from "@/components/layout/page-header";
import { PlaceholderTable } from "@/components/tables/placeholder-table";

export default function InvoicesPage() {
  return (
    <DashboardShell>
      <PageHeader eyebrow="Invoices" title="Invoice monitoring" description="Prepared for invoice status, customer, branch, and payment state review." />
      <div className="space-y-4">
        <PlaceholderCard title="Status filter" description="Draft, pending, partial, paid, refunded, void, and cancelled filter controls." />
        <PlaceholderTable columns={["Invoice", "Customer", "Status", "Total", "Remaining"]} />
      </div>
    </DashboardShell>
  );
}
