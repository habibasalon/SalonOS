import Link from "next/link";
import { getPublicEnv } from "@/lib/config/env";

export function TopBar() {
  const env = getPublicEnv();
  return (
    <header className="sticky top-0 z-10 border-b border-salon-line bg-[#fbf8f6]/90 px-4 py-4 backdrop-blur md:px-8">
      <div className="flex flex-col gap-3 md:flex-row md:items-center md:justify-between">
        <div>
          <p className="text-sm text-salon-muted">Owner dashboard foundation</p>
          <h2 className="text-xl font-semibold text-salon-ink">SalonOS Web Dashboard</h2>
        </div>
        <div className="flex flex-wrap items-center gap-3 text-sm">
          <span className={`rounded-full px-3 py-1 ${env.isSupabaseConfigured ? "bg-emerald-50 text-emerald-700" : "bg-amber-50 text-amber-700"}`}>
            {env.isSupabaseConfigured ? "Supabase configured" : "Supabase setup needed"}
          </span>
          <span className="rounded-full bg-white px-3 py-1 text-salon-muted shadow-sm">Role placeholder: OWNER</span>
          <Link href="/login" className="rounded-full border border-salon-line bg-white px-3 py-1 text-salon-ink">
            Sign out
          </Link>
        </div>
      </div>
    </header>
  );
}
