package com.report.dto;

public record StockMovementSummaryRow(String medicineId, String medicineName, long incoming, long outgoing, long netChange) {  }
