import { MetricCard } from "@/components/cards/metric-card";
import { PlaceholderCard } from "@/components/cards/placeholder-card";
import { DashboardShell } from "@/components/layout/dashboard-shell";
import { PageHeader } from "@/components/layout/page-header";
import { ConfigurationNotice } from "@/components/states/configuration-notice";

export default function DashboardPage() {
  return (
    <DashboardShell>
      <ConfigurationNotice />
      <PageHeader
        eyebrow="Dashboard home"
        title="Owner visibility foundation"
        description="Static placeholders for the cloud dashboard that will read Supabase business data synced from Android POS devices."
      />
      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
        <MetricCard label="Today sales" value="Pending" helper="Will use captured payments, not receipt prints." />
        <MetricCard label="Appointments" value="Pending" helper="Today schedule and completion status." />
        <MetricCard label="Low stock" value="Pending" helper="Catalog inventory threshold summary." />
        <MetricCard label="Sync health" value="Pending" helper="Outbox, conflicts, and device freshness." />
      </div>
      <div className="mt-6 grid gap-4 lg:grid-cols-2">
        <PlaceholderCard title="Sales pulse" description="Future chart area for gross sales, net sales, refunds, and payment method mix." />
        <PlaceholderCard title="Operations queue" description="Future list for upcoming appointments, failed sync mutations, and low-stock products." />
      </div>
    </DashboardShell>
  );
}
