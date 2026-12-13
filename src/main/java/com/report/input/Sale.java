package com.report.input;

public record Sale(String id, java.time.LocalDate date, java.util.List<SaleItem> items) { public Sale { items = java.util.List.copyOf(items); } }
