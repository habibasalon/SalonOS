import type { ISODateTime, UUID } from "@/lib/types/common";

export type SyncMutationSummary = {
  entityType: string;
  operation: string;
  pendingCount: number;
  failedCount: number;
  oldestPendingAt?: ISODateTime | null;
};

export type SyncConflictSummary = {
  entityType: string;
  conflictCount: number;
  newestConflictAt?: ISODateTime | null;
};

export type DeviceSyncStatus = {
  deviceId: string;
  branchId: UUID | string;
  lastSeenAt?: ISODateTime | null;
  lastPushedAt?: ISODateTime | null;
  lastPulledAt?: ISODateTime | null;
  status: "ONLINE" | "OFFLINE" | "STALE" | "UNKNOWN";
};

export type BranchSyncHealth = {
  branchId: UUID | string;
  branchName: string;
  pendingMutations: number;
  failedMutations: number;
  conflictCount: number;
  devices: DeviceSyncStatus[];
};
