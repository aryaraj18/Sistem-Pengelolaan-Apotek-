package main.java.com.pos.payment;

import java.math.BigDecimal;
import java.util.Objects;

public abstract class Payment {
    private final BigDecimal amountPaid;
    private boolean confirmed;

    protected Payment(BigDecimal amountPaid) {
        Objects.requireNonNull(amountPaid, "Jumlah pembayaran tidak boleh null");
        if (amountPaid.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Jumlah pembayaran tidak boleh negatif");
        }

        this.amountPaid = amountPaid;
        this.confirmed = false;
    }

    public abstract boolean processPayment(BigDecimal totalAmount);

    public BigDecimal calculateChange(BigDecimal totalAmount) {
        validateTotalAmount(totalAmount);
        if (amountPaid.compareTo(totalAmount) < 0) {
            throw new IllegalStateException("Jumlah pembayaran tidak mencukupi");
        }
        return amountPaid.subtract(totalAmount);
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    protected void setConfirmed(boolean confirmed) {
        this.confirmed = confirmed;
    }

    protected void validateTotalAmount(BigDecimal totalAmount) {
        Objects.requireNonNull(totalAmount, "Total transaksi tidak boleh null");
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Total transaksi tidak boleh negatif");
        }
    }

}
