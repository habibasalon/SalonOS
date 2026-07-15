import { PlaceholderCard } from "@/components/cards/placeholder-card";
import { DashboardShell } from "@/components/layout/dashboard-shell";
import { PageHeader } from "@/components/layout/page-header";

export default function SettingsPage() {
  return (
    <DashboardShell>
      <PageHeader eyebrow="Settings" title="Business settings foundation" description="Prepared for owner-controlled business profile, taxes, receipts, users, and permissions." />
      <div className="grid gap-4 md:grid-cols-2">
        <PlaceholderCard title="Business profile" description="Organization, salon name, contact, and brand settings." />
        <PlaceholderCard title="Tax settings" description="Future basis-point tax configuration shared with invoice rules." />
        <PlaceholderCard title="Receipt settings" description="Future receipt header/footer and policy settings, without printer integration." />
        <PlaceholderCard title="User roles" description="Future role assignment and permission review." />
      </div>
    </DashboardShell>
  );
}
