export function PageHeader({ title, eyebrow, description }: { title: string; eyebrow: string; description: string }) {
  return (
    <div className="mb-6">
      <p className="text-sm font-semibold uppercase tracking-[0.18em] text-salon-rose">{eyebrow}</p>
      <h1 className="mt-2 text-3xl font-semibold text-salon-ink">{title}</h1>
      <p className="mt-3 max-w-3xl text-sm leading-6 text-salon-muted">{description}</p>
    </div>
  );
}
