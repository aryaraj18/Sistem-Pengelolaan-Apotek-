package main.java.com.pos.service;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

import main.java.com.pos.entity.Sale;
import main.java.com.pos.entity.SaleItem;
import main.java.com.pos.payment.Payment;
import main.java.com.pos.payment.CashPayment;
import main.java.com.pos.payment.NonCashPayment;

public class ReceiptService {
    private final NumberFormat currencyFormat;

    public ReceiptService() {
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        this.currencyFormat.setMaximumFractionDigits(0);
        this.currencyFormat.setMinimumFractionDigits(0);
    }

    private String generateReceiptNumber(Sale sale) {
        return "RCPT-" + sale.getTransactionNumber();
    }

    public String formatReceipt(Sale sale) {
        Objects.requireNonNull(sale, "Data transaksi tidak boleh null");
        if (!sale.isCompleted()) {
            throw new IllegalArgumentException("Struk hanya dapat dibuat untuk transaksi yang selesai");
        }

        Payment payment = sale.getPayment();
        if (payment == null || !payment.isConfirmed()) {
            throw new IllegalArgumentException("Pembayaran transaksi belum dikonfirmasi");
        }

        StringBuilder receipt = new StringBuilder();
        String separator = "========================================";
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd-MM-yyy HH:mm:ss");
        receipt.append(separator).append("\n");
        receipt.append("             APOTEK MANAGEMENT\n");
        receipt.append("No. Struk       : ").append(generateReceiptNumber(sale)).append("\n");
        receipt.append("No. Transaksi   : ").append(sale.getTransactionNumber()).append("\n");
        receipt.append("ID Kasir        : ").append(sale.getCashierId()).append("\n");
        receipt.append("Tanggal         : ").append(sale.getCreatedAt().format(dateFormat)).append("\n");
        receipt.append(separator).append("\n");
        receipt.append("              DETAIL PEMBELIAN\n");
        receipt.append(separator).append("\n");

        for (SaleItem item : sale.getItems()) {
            receipt.append(formatItem(item));
        }

        receipt.append(separator).append("\n");
        receipt.append("Subtotal        : ").append(formatMoney(sale.getSubTotal())).append("\n");
        receipt.append("Diskon          : ").append(formatMoney(sale.getDiscountTotal())).append("\n");
        receipt.append("----------------------------------------\n");
        receipt.append("TOTAL           : ").append(formatMoney(sale.getTotal())).append("\n");
        receipt.append(separator).append("\n");
        receipt.append("             INFORMASI PEMBAYARAN\n");
        receipt.append(separator).append("\n");
        receipt.append("Metode          : ");

        if (payment instanceof CashPayment) {
            receipt.append("Tunai\n");
            receipt.append("Uang Diterima   : ").append(formatMoney(payment.getAmountPaid())).append("\n");
            receipt.append("Kembalian       : ").append(formatMoney(payment.calculateChange(sale.getTotal())))
                    .append("\n");
        } else if (payment instanceof NonCashPayment) {
            NonCashPayment nonCashPayment = (NonCashPayment) payment;
            receipt.append("Non-Tunai\n");
            receipt.append("Referensi       : ").append(nonCashPayment.getPaymentReference()).append("\n");
            receipt.append("Nominal Dibayar : ").append(formatMoney(payment.getAmountPaid())).append("\n");
        } else {
            receipt.append(payment.getClass().getSimpleName()).append("\n");
        }

        receipt.append(separator).append("\n");
        receipt.append("       TERIMA KASIH TELAH BERBELANJA\n");
        receipt.append("           SEMOGA SEHAT SELALU\n");
        receipt.append(separator).append("\n");
        return receipt.toString();
    }

    // Format item
    public String formatItem(SaleItem item) {
        Objects.requireNonNull(item, "Item tidak boleh null");
        StringBuilder result = new StringBuilder();
        result.append(item.getMedicineNameSnapshot()).append("\n");
        result.append(item.getQuantity()).append(" x ").append(formatMoney(item.getUnitPrice())).append("\n");

        if (item.getDiscountAmount().compareTo(java.math.BigDecimal.ZERO) > 0) {
            result.append("Diskon          : ").append(formatMoney(item.getDiscountAmount())).append("\n");
        }
        result.append("Total Item      : ").append(formatMoney(item.getLineTotal())).append("\n\n");

        return result.toString();
    }

    // Format currency
    private String formatMoney(java.math.BigDecimal amount) {
        return currencyFormat.format(amount);
    }
}