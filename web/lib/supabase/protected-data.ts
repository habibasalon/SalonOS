import { createServerSupabaseClient } from "@/lib/supabase/server";

export type ProtectedRowsResult<T> =
  | { status: "not_configured"; rows: T[]; organizationId: null; error: null }
  | { status: "needs_login"; rows: T[]; organizationId: null; error: null }
  | { status: "ok"; rows: T[]; organizationId: string; error: null }
  | { status: "error"; rows: T[]; organizationId: null; error: string };

type MembershipRow = {
  organization_id: string;
};

export async function fetchProtectedRows<T extends Record<string, unknown>>(
  table: string,
  columns: string,
  limit = 25
): Promise<ProtectedRowsResult<T>> {
  const supabase = createServerSupabaseClient();
  if (!supabase) {
    return { status: "not_configured", rows: [], organizationId: null, error: null };
  }

  const { data: userData, error: userError } = await supabase.auth.getUser();
  if (userError || !userData.user) {
    return { status: "needs_login", rows: [], organizationId: null, error: null };
  }

  const { data: membership, error: membershipError } = await supabase
    .from("organization_memberships")
    .select("organization_id")
    .eq("auth_user_id", userData.user.id)
    .eq("status", "active")
    .limit(1)
    .maybeSingle<MembershipRow>();

  if (membershipError) {
    return { status: "error", rows: [], organizationId: null, error: "Membership check failed." };
  }
  if (!membership) {
    return { status: "needs_login", rows: [], organizationId: null, error: null };
  }

  const { data, error } = await supabase
    .from(table)
    .select(columns)
    .eq("organization_id", membership.organization_id)
    .order("updated_at", { ascending: false })
    .limit(limit);

  if (error) {
    return { status: "error", rows: [], organizationId: null, error: "Protected data query failed." };
  }

  return {
    status: "ok",
    rows: (data ?? []) as unknown as T[],
    organizationId: membership.organization_id,
    error: null
  };
}

export function protectedRowsMessage(result: ProtectedRowsResult<Record<string, unknown>>): string {
  switch (result.status) {
    case "not_configured":
      return "Supabase environment is not configured.";
    case "needs_login":
      return "Cloud owner login is required.";
    case "error":
      return result.error ?? "Unable to load protected data.";
    case "ok":
      return result.rows.length === 0 ? "No synced records yet." : "";
  }
}
