package com.report.input;

import java.math.BigDecimal;

public record SaleItem(Medicine medicine, int quantity, BigDecimal unitPrice, BigDecimal discount) {
    public SaleItem(Medicine medicine, int quantity, BigDecimal unitPrice) {
        this(medicine, quantity, unitPrice, BigDecimal.ZERO);
    }
    public BigDecimal netAmount() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity)).subtract(discount);
    }
}
