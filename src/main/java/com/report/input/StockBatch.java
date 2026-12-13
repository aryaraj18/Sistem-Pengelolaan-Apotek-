package com.report.input;

public record StockBatch(String id, Medicine medicine, int quantity, java.time.LocalDate expiryDate) {  }
