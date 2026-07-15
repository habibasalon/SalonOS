export function EmptyState({ title, message }: { title: string; message: string }) {
  return (
    <div className="rounded-xl border border-salon-line bg-white p-8 text-center shadow-soft">
      <h3 className="text-lg font-semibold text-salon-ink">{title}</h3>
      <p className="mx-auto mt-2 max-w-xl text-sm leading-6 text-salon-muted">{message}</p>
    </div>
  );
}
