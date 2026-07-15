export function PlaceholderCard({ title, description }: { title: string; description: string }) {
  return (
    <section className="rounded-xl border border-dashed border-salon-line bg-white/70 p-5">
      <p className="text-sm font-semibold uppercase tracking-[0.14em] text-salon-rose">Placeholder</p>
      <h3 className="mt-2 text-lg font-semibold text-salon-ink">{title}</h3>
      <p className="mt-2 text-sm leading-6 text-salon-muted">{description}</p>
    </section>
  );
}
