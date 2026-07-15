import { ConfigurationNotice } from "@/components/states/configuration-notice";

export default function LoginPage() {
  return (
    <main className="min-h-screen bg-[#fbf8f6] px-4 py-10">
      <div className="mx-auto max-w-md rounded-2xl border border-salon-line bg-white p-8 shadow-soft">
        <p className="text-sm font-semibold uppercase tracking-[0.18em] text-salon-rose">SalonOS</p>
        <h1 className="mt-2 text-3xl font-semibold text-salon-ink">Dashboard sign in</h1>
        <p className="mt-3 text-sm leading-6 text-salon-muted">
          Auth is scaffolded for Supabase. Real sign-in is deferred until cloud schema and production auth policies are ready.
        </p>
        <div className="mt-6">
          <ConfigurationNotice />
        </div>
        <form className="mt-6 space-y-4">
          <label className="block">
            <span className="text-sm font-medium text-salon-muted">Email</span>
            <input disabled className="mt-2 w-full rounded-lg border border-salon-line px-4 py-3" placeholder="owner@example.com" />
          </label>
          <label className="block">
            <span className="text-sm font-medium text-salon-muted">Password</span>
            <input disabled className="mt-2 w-full rounded-lg border border-salon-line px-4 py-3" placeholder="Configured later" type="password" />
          </label>
          <button disabled className="w-full rounded-lg bg-salon-rose px-4 py-3 text-sm font-semibold text-white opacity-60">
            Sign in placeholder
          </button>
        </form>
      </div>
    </main>
  );
}
