import type { AuditedRecord, MoneyMinor, UUID } from "@/lib/types/common";

export type CatalogItemType = "SERVICE" | "PRODUCT" | "PACKAGE" | "GIFT_CARD";
export type CatalogItemStatus = "ACTIVE" | "INACTIVE" | "ARCHIVED";
export type StockMovementType =
  | "INITIAL_STOCK"
  | "PURCHASE"
  | "SALE"
  | "SERVICE_CONSUMPTION"
  | "ADJUSTMENT_IN"
  | "ADJUSTMENT_OUT"
  | "RETURN"
  | "WASTAGE";

export type CatalogItem = AuditedRecord & {
  type: CatalogItemType;
  categoryId?: UUID | null;
  sku?: string | null;
  barcode?: string | null;
  name: string;
  status: CatalogItemStatus;
  basePrice: MoneyMinor;
  costPrice?: MoneyMinor | null;
  durationMinutes?: number | null;
  trackInventory: boolean;
  stockQuantity: number;
  lowStockThreshold?: number | null;
  unit?: string | null;
  commissionRateBasisPoints?: number | null;
};

export type StockMovement = AuditedRecord & {
  catalogItemId: UUID;
  movementType: StockMovementType;
  quantity: number;
  unitCost?: MoneyMinor | null;
  reason?: string | null;
};
