package com.pos.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import com.pos.payment.Payment;

public class Sale {
    private Long id;
    private final String transactionNumber;
    private final Long cashierId;
    private final List<SaleItem> items;
    private BigDecimal subTotal;
    private BigDecimal discountTotal;
    private BigDecimal total;
    private Payment payment;
    private boolean completed;
    private boolean cancelled;
    private final LocalDateTime createdAt;

    public Sale(String transactionNumber, Long cashierId) {
        this(transactionNumber, cashierId, LocalDateTime.now());
    }

    public Sale(String transactionNumber, Long cashierId, LocalDateTime createdAt) {
        Objects.requireNonNull(transactionNumber, "Nomor transaksi tidak boleh null");
        Objects.requireNonNull(cashierId, "ID kasir tidak boleh null");
        Objects.requireNonNull(createdAt, "Tanggal transaksi tidak boleh null");

        if (transactionNumber.isBlank()) {
            throw new IllegalArgumentException("Nomor transaksi tidak boleh kosong");
        }

        if (cashierId <= 0) {
            throw new IllegalArgumentException("ID kasir harus lebih besar dari 0");
        }

        this.transactionNumber = transactionNumber.trim();
        this.cashierId = cashierId;
        this.items = new ArrayList<>();
        this.subTotal = BigDecimal.ZERO;
        this.discountTotal = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
        this.payment = null;
        this.completed = false;
        this.cancelled = false;
        this.createdAt = createdAt;
    }

    public void addItem(SaleItem item) {
        validateCanBeModified();

        Objects.requireNonNull(item, "Item tidak boleh null");

        item.calculateLineTotal();
        items.add(item);
        calculateTotal();
    }

    public void removeItem(Long saleItemId) {
        validateCanBeModified();

        Objects.requireNonNull(saleItemId, "ID item tidak boleh null");
        boolean removed = items.removeIf(item -> item.getId() != null && saleItemId.equals(item.getId()));

        if (!removed) {
            throw new IllegalArgumentException("Item dengan ID " + saleItemId + " tidak ditemukan");
        }
        calculateTotal();
    }

    public void removeItemByMedicineId(Long medicineId) {
        validateCanBeModified();

        Objects.requireNonNull(medicineId, "ID obat tidak boleh null");
        boolean removed = false;
        for (int i = 0; i < items.size(); i++) {
            if (medicineId.equals(items.get(i).getMedicineId())) {
                items.remove(i);
                removed = true;
                break;
            }
        }

        if (!removed) {
            throw new IllegalArgumentException("Obat dengan ID " + medicineId + " tidak ditemukan");
        }
        calculateTotal();
    }

    public void updateItemQuantity(Long medicineId, int newQuantity) {
        validateCanBeModified();

        Objects.requireNonNull(medicineId, "ID obat tidak boleh null");
        for (SaleItem item : items) {
            if (medicineId.equals(item.getMedicineId())) {
                item.changeQuantity(newQuantity);
                calculateTotal();
                return;
            }
        }
        throw new IllegalArgumentException("Obat dengan ID " + medicineId + " tidak ditemukan");
    }

    // Kalkulasi subtotal dan total
    public BigDecimal calculateSubtotal() {
        BigDecimal result = BigDecimal.ZERO;
        for (SaleItem item : items) {
            result = result.add(item.calculateSubTotal());
        }
        this.subTotal = result;
        return subTotal;
    }

    public BigDecimal calculateDiscountTotal() {
        BigDecimal result = BigDecimal.ZERO;
        for (SaleItem item : items) {
            result = result.add(item.getDiscountAmount());
        }
        this.discountTotal = result;
        return discountTotal;
    }

    public BigDecimal calculateTotal() {
        BigDecimal subtotal = calculateSubtotal();
        BigDecimal discountTotal = calculateDiscountTotal();
        this.total = subtotal.subtract(discountTotal);
        return total;
    }

    public void applyPayment(Payment payment) {
        validateCanBeModified();

        Objects.requireNonNull(payment, "Pembayaran tidak boleh null");
        if (items.isEmpty()) {
            throw new IllegalStateException("Transaksi tidak memiliki item");
        }

        BigDecimal transactionTotal = calculateTotal();
        boolean paymentSuccessful = payment.processPayment(transactionTotal);
        if (!paymentSuccessful || !payment.isConfirmed()) {
            throw new IllegalStateException("Pembayaran gagal atau tidak dikonfirmasi");
        }
        this.payment = payment;
    }

    // Transaction state management
    public void markCompleted() {
        validateTransaction();
        if (items.isEmpty()) {
            throw new IllegalStateException("Transaksi tidak memiliki item");
        }

        if (payment == null || !payment.isConfirmed()) {
            throw new IllegalStateException("Pembayaran belum diterapkan atau tidak dikonfirmasi");
        }

        calculateTotal();
        this.completed = true;
    }

    public void cancelPendingSale(String reason) {
        validateTransaction();
        if (payment != null && payment.isConfirmed()) {
            throw new IllegalStateException("Transaksi sudah dibayar, tidak dapat dibatalkan");
        }

        Objects.requireNonNull(reason, "Alasan tidak boleh null");
        if (reason.isBlank()) {
            throw new IllegalArgumentException("Alasan tidak boleh kosong");
        }
        this.cancelled = true;
    }

    public void validateTransaction() {
        if (completed) {
            throw new IllegalStateException("Transaksi sudah selesai, tidak dapat diubah");
        }

        if (cancelled) {
            throw new IllegalStateException("Transaksi sudah dibatalkan, tidak dapat diubah");
        }
    }

    public void validateCanBeModified() {
        validateTransaction();
        if (payment != null && payment.isConfirmed()) {
            throw new IllegalStateException("Transaksi sudah dibayar, tidak dapat diubah");
        }
    }

    // JDBC related methods support
    public void setId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID harus lebih besar dari 0");
        }

        this.id = id;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getTransactionNumber() {
        return transactionNumber;
    }

    public Long getCashierId() {
        return cashierId;
    }

    public List<SaleItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public BigDecimal getSubTotal() {
        return calculateSubtotal();
    }

    public BigDecimal getDiscountTotal() {
        return calculateDiscountTotal();
    }

    public BigDecimal getTotal() {
        return calculateTotal();
    }

    public Payment getPayment() {
        return payment;
    }

    public boolean isCompleted() {
        return completed;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
