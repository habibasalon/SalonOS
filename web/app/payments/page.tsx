import { PlaceholderCard } from "@/components/cards/placeholder-card";
import { DashboardShell } from "@/components/layout/dashboard-shell";
import { PageHeader } from "@/components/layout/page-header";
import { PlaceholderTable } from "@/components/tables/placeholder-table";

export default function PaymentsPage() {
  return (
    <DashboardShell>
      <PageHeader eyebrow="Payments" title="Payment visibility" description="Prepared for captured payments, split tenders, refunds, and failed payment review." />
      <div className="space-y-4">
        <PlaceholderCard title="Method and status filters" description="Cash, card, bank transfer, JazzCash, EasyPaisa, advances, captured, failed, refunded." />
        <PlaceholderTable columns={["Payment", "Invoice", "Method", "Status", "Amount"]} />
      </div>
    </DashboardShell>
  );
}
