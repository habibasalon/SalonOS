import { SearchPlaceholder } from "@/components/forms/search-placeholder";
import { DashboardShell } from "@/components/layout/dashboard-shell";
import { PageHeader } from "@/components/layout/page-header";
import { ProtectedDataTable } from "@/components/tables/protected-data-table";
import { fetchProtectedRows } from "@/lib/supabase/protected-data";

type CustomerRow = {
  id: string;
  first_name: string;
  last_name: string | null;
  phone: string | null;
  total_visits: number;
  total_spent_minor: number;
  status: string;
};

export default async function CustomersPage() {
  const customers = await fetchProtectedRows<CustomerRow>(
    "customers",
    "id,first_name,last_name,phone,total_visits,total_spent_minor,status,updated_at"
  );

  return (
    <DashboardShell>
      <PageHeader eyebrow="Customers" title="Customer overview" description="RLS-protected customer rows synced from offline Android devices." />
      <div className="space-y-4">
        <SearchPlaceholder label="Customer search" />
        <ProtectedDataTable
          result={customers}
          columns={[
            { label: "Name", value: (row) => `${row.first_name} ${row.last_name ?? ""}`.trim() },
            { label: "Phone", value: "phone" },
            { label: "Visits", value: "total_visits" },
            { label: "Total spend", value: (row) => row.total_spent_minor },
            { label: "Status", value: "status" }
          ]}
        />
      </div>
    </DashboardShell>
  );
}
