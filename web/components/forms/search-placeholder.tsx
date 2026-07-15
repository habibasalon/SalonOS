export function SearchPlaceholder({ label }: { label: string }) {
  return (
    <label className="block">
      <span className="text-sm font-medium text-salon-muted">{label}</span>
      <input
        disabled
        placeholder="Search will connect after Supabase schema is ready"
        className="mt-2 w-full rounded-lg border border-salon-line bg-white px-4 py-3 text-sm text-salon-muted"
      />
    </label>
  );
}
