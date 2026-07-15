import type { MoneyMinor } from "@/lib/types/common";

export type ReportDateRangePreset = "TODAY" | "YESTERDAY" | "THIS_WEEK" | "LAST_WEEK" | "THIS_MONTH" | "LAST_MONTH" | "CUSTOM";

export type ReportDateRange = {
  preset: ReportDateRangePreset;
  startDate: string;
  endDateInclusive: string;
};

export type DashboardSummary = {
  dateRange: ReportDateRange;
  grossSales: MoneyMinor;
  netSales: MoneyMinor;
  refundTotal: MoneyMinor;
  invoiceCount: number;
  appointmentCount: number;
  lowStockCount: number;
  blockedMetrics: string[];
};
