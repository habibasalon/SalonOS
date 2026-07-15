import { protectedRowsMessage, type ProtectedRowsResult } from "@/lib/supabase/protected-data";

type Column<T> = {
  label: string;
  value: keyof T | ((row: T) => string | number | null | undefined);
};

export function ProtectedDataTable<T extends Record<string, unknown>>({
  result,
  columns
}: {
  result: ProtectedRowsResult<T>;
  columns: Column<T>[];
}) {
  const message = protectedRowsMessage(result as ProtectedRowsResult<Record<string, unknown>>);

  return (
    <div className="overflow-hidden rounded-xl border border-salon-line bg-white shadow-soft">
      <div className="grid gap-px bg-salon-line" style={{ gridTemplateColumns: `repeat(${columns.length}, minmax(0, 1fr))` }}>
        {columns.map((column) => (
          <div key={column.label} className="bg-salon-blush px-4 py-3 text-sm font-semibold text-salon-ink">
            {column.label}
          </div>
        ))}
      </div>
      {message ? (
        <div className="px-4 py-10 text-center text-sm text-salon-muted">{message}</div>
      ) : (
        <div className="divide-y divide-salon-line">
          {result.rows.map((row, index) => (
            <div key={String(row.id ?? index)} className="grid" style={{ gridTemplateColumns: `repeat(${columns.length}, minmax(0, 1fr))` }}>
              {columns.map((column) => {
                const rawValue = typeof column.value === "function" ? column.value(row) : row[column.value];
                return (
                  <div key={column.label} className="px-4 py-3 text-sm text-salon-ink">
                    {String(rawValue ?? "-")}
                  </div>
                );
              })}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
