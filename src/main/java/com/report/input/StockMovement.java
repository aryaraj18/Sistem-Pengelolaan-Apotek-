package com.report.input;

public record StockMovement(String id, Medicine medicine, java.time.LocalDate date, int quantityChange, String reason) {  }
