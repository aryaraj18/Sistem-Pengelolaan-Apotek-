package com.report.dto;

public record LowStockAlertRow(String medicineId, String medicineName, int availableStock, int minimumStock) {  }
