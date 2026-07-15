import Link from "next/link";
import { navItems } from "@/components/navigation/nav-items";

export function Sidebar() {
  return (
    <aside className="hidden min-h-screen w-72 border-r border-salon-line bg-white/80 px-5 py-6 lg:block">
      <Link href="/dashboard" className="block">
        <p className="text-sm font-semibold uppercase tracking-[0.18em] text-salon-rose">SalonOS</p>
        <h1 className="mt-1 text-2xl font-semibold text-salon-ink">Habiba Admin</h1>
      </Link>
      <nav className="mt-8 space-y-1">
        {navItems.map((item) => (
          <Link
            key={item.href}
            href={item.href}
            className="block rounded-lg px-3 py-3 text-sm font-medium text-salon-muted transition hover:bg-salon-blush hover:text-salon-ink"
          >
            <span className="block text-salon-ink">{item.label}</span>
            <span className="text-xs text-salon-muted">{item.description}</span>
          </Link>
        ))}
      </nav>
    </aside>
  );
}
