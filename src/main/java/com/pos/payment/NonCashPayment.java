package main.java.com.pos.payment;

import java.math.BigDecimal;
import java.util.Objects;

public class NonCashPayment extends Payment {
    private final String paymentReference;

    public NonCashPayment(BigDecimal amountPaid, String paymentReference) {
        super(amountPaid);
        Objects.requireNonNull(paymentReference, "Referensi pembayaran tidak boleh null");
        if (paymentReference.isBlank()) {
            throw new IllegalArgumentException("Referensi pembayaran tidak boleh kosong");
        }

        this.paymentReference = paymentReference.trim();
    }

    @Override
    public boolean processPayment(BigDecimal totalAmount) {
        validateTotalAmount(totalAmount);
        boolean voidAmount = getAmountPaid().compareTo(totalAmount) == 0;
        boolean validReference = paymentReference != null && !paymentReference.isBlank();
        boolean confirmed = voidAmount && validReference;

        setConfirmed(confirmed);
        return confirmed;
    }

    @Override
    public BigDecimal calculateChange(BigDecimal totalAmount) {
        validateTotalAmount(totalAmount);
        if (!isConfirmed() || getAmountPaid().compareTo(totalAmount) != 0) {
            throw new IllegalStateException(
                    "Pembayaran belum berhasil" + " atau jumlah pembayaran tidak sesuai dengan total transaksi");
        }
        return BigDecimal.ZERO;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

}
