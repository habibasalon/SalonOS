import { DashboardShell } from "@/components/layout/dashboard-shell";
import { PageHeader } from "@/components/layout/page-header";
import { ProtectedDataTable } from "@/components/tables/protected-data-table";
import { fetchProtectedRows } from "@/lib/supabase/protected-data";

type BranchRow = {
  id: string;
  name: string;
  branch_code: string;
  status: string;
  updated_at: string;
};

export default async function BranchesPage() {
  const branches = await fetchProtectedRows<BranchRow>(
    "branches",
    "id,name,branch_code,status,updated_at"
  );

  return (
    <DashboardShell>
      <PageHeader eyebrow="Branches" title="Branch management" description="RLS-protected branch rows for the authenticated organization." />
      <div className="space-y-4">
        <ProtectedDataTable
          result={branches}
          columns={[
            { label: "Branch", value: "name" },
            { label: "Code", value: "branch_code" },
            { label: "Status", value: "status" },
            { label: "Updated", value: "updated_at" }
          ]}
        />
      </div>
    </DashboardShell>
  );
}
