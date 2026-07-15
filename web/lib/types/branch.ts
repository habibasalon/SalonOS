import type { AuditedRecord } from "@/lib/types/common";

export type Branch = AuditedRecord & {
  name: string;
  timezone: string;
  phone?: string | null;
  address?: string | null;
  status: "ACTIVE" | "INACTIVE";
};
