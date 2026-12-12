package main.java.com.pos.payment;

import java.math.BigDecimal;
import java.util.Objects;

public class CashPayment extends Payment {
    private final BigDecimal cashReceived;

    public CashPayment(BigDecimal cashReceived) {
        super(Objects.requireNonNull(cashReceived, "Uang yang diterima tidak boleh null"));
        this.cashReceived = cashReceived;
    }

    @Override
    public boolean processPayment(BigDecimal totalAmount) {
        validateTotalAmount(totalAmount);
        boolean sufficient = cashReceived.compareTo(totalAmount) >= 0;
        setConfirmed(sufficient);
        return sufficient;
    }

    @Override
    public BigDecimal calculateChange(BigDecimal totalAmount) {
        validateCashReceived(totalAmount);
        return cashReceived.subtract(totalAmount);
    }

    private void validateCashReceived(BigDecimal totalAmount) {
        validateTotalAmount(totalAmount);
        if (cashReceived.compareTo(totalAmount) < 0) {
            throw new IllegalStateException("Uang yang diterima tidak mencukupi");
        }
    }

    public BigDecimal getCashReceived() {
        return cashReceived;
    }
}
