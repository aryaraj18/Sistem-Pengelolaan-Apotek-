package main.java.com.pos.entity;

import java.math.BigDecimal;
import java.util.Objects;

public class SaleItem {
    private Long id;
    private final Long medicineId;
    private final String medicineNameSnapshot;
    private int quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal discountAmount;
    private BigDecimal lineTotal;

    public SaleItem(Long medicineId, String medicineNameSnapshot, int quantity,
            BigDecimal unitPrice, BigDecimal discountAmount) {
        this.medicineId = Objects.requireNonNull(medicineId, "ID obat tidak boleh null");
        this.medicineNameSnapshot = Objects.requireNonNull(medicineNameSnapshot, "Nama obat tidak boleh null");
        this.quantity = quantity;
        this.unitPrice = Objects.requireNonNull(unitPrice, "Harga satuan tidak boleh null");
        this.discountAmount = Objects.requireNonNull(discountAmount, "Jumlah diskon tidak boleh null");

        validateMedicine();
        validateQuantity();
        validateUnitPrice();
        validateDiscount();

        this.lineTotal = calculateLineTotal();
    }

    public BigDecimal calculateSubTotal() {
        validateQuantity();
        validateDiscount();

        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public BigDecimal calculateLineTotal() {
        validateQuantity();
        validateUnitPrice();
        validateDiscount();

        lineTotal = calculateSubTotal().subtract(discountAmount);
        return lineTotal;
    }

    public void changeQuantity(int newQuantity) {
        if (newQuantity <= 0) {
            throw new IllegalArgumentException("Kuantitas harus lebih besar dari 0");
        }

        BigDecimal newSubtotal = unitPrice.multiply(BigDecimal.valueOf(newQuantity));

        if (discountAmount.compareTo(newSubtotal) > 0) {
            throw new IllegalArgumentException("Jumlah diskon tidak boleh lebih besar dari total harga item");
        }

        this.quantity = newQuantity;
        this.lineTotal = calculateLineTotal();
    }

    public void validateMedicine() {
        if (medicineId <= 0) {
            throw new IllegalArgumentException("ID obat harus lebih besar dari 0");
        }

        if (medicineNameSnapshot.isBlank()) {
            throw new IllegalArgumentException("Nama obat tidak boleh kosong");
        }
    }

    public void validateQuantity() {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Kuantitas harus lebih besar dari 0");
        }
    }

    public void validateUnitPrice() {
        if (unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Harga satuan tidak boleh negatif");
        }
    }

    public void validateDiscount() {
        if (discountAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Jumlah diskon tidak boleh negatif");
        }

        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));

        if (discountAmount.compareTo(subtotal) > 0) {
            throw new IllegalArgumentException("Diskon tidak boleh melebihi subtotal");
        }
    }

    public void setId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID harus lebih besar dari 0");
        }

        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public Long getMedicineId() {
        return medicineId;
    }

    public String getMedicineNameSnapshot() {
        return medicineNameSnapshot;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public BigDecimal getLineTotal() {
        return calculateLineTotal();
    }
}