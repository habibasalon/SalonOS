import { DashboardShell } from "@/components/layout/dashboard-shell";
import { PageHeader } from "@/components/layout/page-header";
import { ProtectedDataTable } from "@/components/tables/protected-data-table";
import { fetchProtectedRows } from "@/lib/supabase/protected-data";

type InvoiceRow = {
  id: string;
  invoice_number: string;
  status: string;
  grand_total_minor: number;
  remaining_amount_minor: number;
  currency: string;
  updated_at: string;
};

export default async function InvoicesPage() {
  const invoices = await fetchProtectedRows<InvoiceRow>(
    "invoices",
    "id,invoice_number,status,grand_total_minor,remaining_amount_minor,currency,updated_at"
  );

  return (
    <DashboardShell>
      <PageHeader eyebrow="Invoices" title="Invoice monitoring" description="Prepared for invoice status, customer, branch, and payment state review." />
      <ProtectedDataTable
        result={invoices}
        columns={[
          { label: "Invoice", value: "invoice_number" },
          { label: "Status", value: "status" },
          { label: "Total", value: (row) => `${row.grand_total_minor} ${row.currency}` },
          { label: "Remaining", value: (row) => `${row.remaining_amount_minor} ${row.currency}` }
        ]}
      />
    </DashboardShell>
  );
}
