import { DashboardShell } from "@/components/layout/dashboard-shell";
import { PageHeader } from "@/components/layout/page-header";
import { ProtectedDataTable } from "@/components/tables/protected-data-table";
import { fetchProtectedRows } from "@/lib/supabase/protected-data";

type PaymentRow = {
  id: string;
  payment_number: string;
  status: string;
  total_amount_minor: number;
  currency: string;
  received_at: string;
  updated_at: string;
};

export default async function PaymentsPage() {
  const payments = await fetchProtectedRows<PaymentRow>(
    "payments",
    "id,payment_number,status,total_amount_minor,currency,received_at,updated_at"
  );

  return (
    <DashboardShell>
      <PageHeader eyebrow="Payments" title="Payment visibility" description="Prepared for captured payments, split tenders, refunds, and failed payment review." />
      <ProtectedDataTable
        result={payments}
        columns={[
          { label: "Payment", value: "payment_number" },
          { label: "Status", value: "status" },
          { label: "Amount", value: (row) => `${row.total_amount_minor} ${row.currency}` },
          { label: "Received", value: "received_at" }
        ]}
      />
    </DashboardShell>
  );
}
