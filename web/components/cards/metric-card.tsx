export function MetricCard({ label, value, helper }: { label: string; value: string; helper: string }) {
  return (
    <section className="rounded-xl border border-salon-line bg-white p-5 shadow-soft">
      <p className="text-sm font-medium text-salon-muted">{label}</p>
      <p className="mt-3 text-3xl font-semibold text-salon-ink">{value}</p>
      <p className="mt-2 text-sm text-salon-muted">{helper}</p>
    </section>
  );
}
