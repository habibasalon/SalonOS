export function PlaceholderTable({ columns }: { columns: string[] }) {
  return (
    <div className="overflow-hidden rounded-xl border border-salon-line bg-white shadow-soft">
      <div className="grid gap-px bg-salon-line" style={{ gridTemplateColumns: `repeat(${columns.length}, minmax(0, 1fr))` }}>
        {columns.map((column) => (
          <div key={column} className="bg-salon-blush px-4 py-3 text-sm font-semibold text-salon-ink">
            {column}
          </div>
        ))}
      </div>
      <div className="px-4 py-10 text-center text-sm text-salon-muted">No cloud records connected yet.</div>
    </div>
  );
}
