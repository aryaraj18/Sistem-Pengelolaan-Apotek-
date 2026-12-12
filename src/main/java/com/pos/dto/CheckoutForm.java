package main.java.com.pos.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CheckoutForm {

    private List<CheckoutItemForm> items;
    private String paymentMethod;
    private BigDecimal cashReceived;
    private String paymentReference;

    public CheckoutForm() {
        this.items = new ArrayList<>();
    }

    public CheckoutForm(
            List<CheckoutItemForm> items,
            String paymentMethod,
            BigDecimal cashReceived,
            String paymentReference) {

        setItems(items);
        setPaymentMethod(paymentMethod);
        this.cashReceived = cashReceived;
        this.paymentReference = paymentReference;

        validateForm();
    }

    public void validateForm() {

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException(
                    "Daftar item tidak boleh kosong");
        }

        for (CheckoutItemForm item : items) {

            Objects.requireNonNull(
                    item, "Item checkout tidak boleh null");

            if (item.getMedicineId() == null
                    || item.getMedicineId() <= 0) {
                throw new IllegalArgumentException(
                        "ID obat harus lebih besar dari 0");
            }

            item.validateQuantity();
        }

        if ("CASH".equals(paymentMethod)) {

            if (cashReceived == null) {
                throw new IllegalArgumentException(
                        "Uang yang diterima tidak boleh null");
            }

            if (cashReceived.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Uang yang diterima harus lebih besar dari 0");
            }

            if (paymentReference != null) {
                throw new IllegalArgumentException(
                        "Pembayaran tunai tidak membutuhkan referensi pembayaran");
            }

        } else if ("NON_CASH".equals(paymentMethod)) {

            if (paymentReference == null
                    || paymentReference.isBlank()) {
                throw new IllegalArgumentException(
                        "Referensi pembayaran tidak boleh kosong");
            }

            if (cashReceived != null) {
                throw new IllegalArgumentException(
                        "Pembayaran non-tunai tidak membutuhkan uang tunai");
            }

        } else {
            throw new IllegalArgumentException(
                    "Metode pembayaran harus CASH atau NON_CASH");
        }
    }

    public void addItem(CheckoutItemForm item) {

        Objects.requireNonNull(
                item, "Item checkout tidak boleh null");

        if (item.getMedicineId() == null
                || item.getMedicineId() <= 0) {
            throw new IllegalArgumentException(
                    "ID obat tidak valid");
        }

        item.validateQuantity();

        items.add(item);
    }

    // Getters and Setters

    public List<CheckoutItemForm> getItems() {
        return items;
    }

    public void setItems(List<CheckoutItemForm> items) {
        this.items = items == null
                ? new ArrayList<>()
                : new ArrayList<>(items);
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod == null
                ? null
                : paymentMethod.trim().toUpperCase();
    }

    public BigDecimal getCashReceived() {
        return cashReceived;
    }

    public void setCashReceived(BigDecimal cashReceived) {
        this.cashReceived = cashReceived;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }
}