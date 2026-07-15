import { getPublicEnv } from "@/lib/config/env";

export function ConfigurationNotice() {
  const env = getPublicEnv();
  if (env.isSupabaseConfigured) {
    return null;
  }

  return (
    <div className="rounded-xl border border-amber-200 bg-amber-50 px-5 py-4 text-sm text-amber-900">
      Supabase is not configured. Add the public URL and anon key in local environment variables to enable future cloud reads.
      Missing: {env.missingKeys.join(", ")}.
    </div>
  );
}
