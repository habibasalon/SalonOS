import { DashboardShell } from "@/components/layout/dashboard-shell";
import { PageHeader } from "@/components/layout/page-header";
import { ProtectedDataTable } from "@/components/tables/protected-data-table";
import { fetchProtectedRows } from "@/lib/supabase/protected-data";

type CatalogItemRow = {
  id: string;
  name: string;
  item_type: string;
  sku: string | null;
  stock_quantity: number;
  status: string;
};

export default async function InventoryPage() {
  const catalog = await fetchProtectedRows<CatalogItemRow>(
    "catalog_items",
    "id,name,item_type,sku,stock_quantity,status,updated_at"
  );

  return (
    <DashboardShell>
      <PageHeader eyebrow="Catalog" title="Catalog and stock overview" description="RLS-protected service and product rows synced from Android." />
      <div className="mt-4">
        <ProtectedDataTable
          result={catalog}
          columns={[
            { label: "Item", value: "name" },
            { label: "Type", value: "item_type" },
            { label: "SKU", value: "sku" },
            { label: "Stock", value: "stock_quantity" },
            { label: "Status", value: "status" }
          ]}
        />
      </div>
    </DashboardShell>
  );
}
