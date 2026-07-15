import { PlaceholderCard } from "@/components/cards/placeholder-card";
import { DashboardShell } from "@/components/layout/dashboard-shell";
import { PageHeader } from "@/components/layout/page-header";

export default function ReportsPage() {
  return (
    <DashboardShell>
      <PageHeader eyebrow="Reports" title="Business reports foundation" description="Cloud-side report surfaces that will mirror trusted Android analytics rules later." />
      <div className="grid gap-4 md:grid-cols-3">
        <PlaceholderCard title="Sales report" description="Gross sales, net sales, refunds, discounts, taxes, and payment method totals." />
        <PlaceholderCard title="Appointment report" description="Status counts, source mix, no-shows, cancellations, and staff utilization." />
        <PlaceholderCard title="Inventory report" description="Low stock, out of stock, wastage, movement summaries, and top products." />
      </div>
    </DashboardShell>
  );
}
