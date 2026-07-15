import type { Role } from "@/lib/auth/roles";

export type CurrentUser = {
  id: string;
  email: string;
  displayName: string;
  role: Role;
} | null;

export const currentUserPlaceholder: CurrentUser = null;
