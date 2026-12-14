package com.report.dto;

public record DashboardSummary(SalesSummary sales, int lowStockCount, int expiringBatchCount) {  }
