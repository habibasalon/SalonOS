import { PlaceholderCard } from "@/components/cards/placeholder-card";
import { DashboardShell } from "@/components/layout/dashboard-shell";
import { PageHeader } from "@/components/layout/page-header";
import { ProtectedDataTable } from "@/components/tables/protected-data-table";
import { fetchProtectedRows } from "@/lib/supabase/protected-data";

type DeviceRow = {
  id: string;
  device_name: string;
  branch_id: string | null;
  platform: string;
  status: string;
  last_seen_at: string | null;
};

export default async function SyncPage() {
  const devices = await fetchProtectedRows<DeviceRow>(
    "device_registrations",
    "id,device_name,branch_id,platform,status,last_seen_at,updated_at"
  );

  return (
    <DashboardShell>
      <PageHeader eyebrow="Sync" title="Sync monitoring" description="Protected device registration and sync freshness view." />
      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
        <PlaceholderCard title="Outbox health" description="Pending mutation counts by entity and operation." />
        <PlaceholderCard title="Last sync" description="Device last push and pull timestamps." />
        <PlaceholderCard title="Conflicts" description="Conflict counts and review workflow entry points." />
        <PlaceholderCard title="Failed mutations" description="Retryable and permanent failure summaries." />
      </div>
      <div className="mt-4">
        <ProtectedDataTable
          result={devices}
          columns={[
            { label: "Device", value: "device_name" },
            { label: "Branch", value: "branch_id" },
            { label: "Platform", value: "platform" },
            { label: "Status", value: "status" },
            { label: "Last seen", value: "last_seen_at" }
          ]}
        />
      </div>
    </DashboardShell>
  );
}
