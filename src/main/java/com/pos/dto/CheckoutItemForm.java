package main.java.com.pos.dto;

public class CheckoutItemForm {
    private Long medicineId;
    private int quantity;

    public CheckoutItemForm() {
    }

    public CheckoutItemForm(Long medicineId, int quantity) {
        this.medicineId = medicineId;
        this.quantity = quantity;

        validateInput();
    }

    public void validateInput() {
        validateMedicineId();
        validateQuantity();
    }

    private void validateMedicineId() {
        if (medicineId == null || medicineId <= 0) {
            throw new IllegalArgumentException("ID obat harus lebih besar dari 0");
        }
    }

    public void validateQuantity() {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Kuantitas harus lebih besar dari 0");
        }
    }

    // Getter and Setter
    public Long getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(Long medicineId) {
        this.medicineId = medicineId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

}
