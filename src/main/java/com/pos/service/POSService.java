package com.pos.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.LinkedHashMap;
import java.util.Map;

import com.catalog.entity.Medicine;
import com.catalog.service.CatalogService;
import com.inventory.controller.InventoryController;
import com.inventory.service.InventoryService;
import com.pos.dto.CheckoutForm;
import com.pos.dto.CheckoutItemForm;
import com.pos.entity.Sale;
import com.pos.entity.SaleItem;
import com.pos.payment.Payment;
import com.pos.payment.CashPayment;
import com.pos.payment.NonCashPayment;
import com.pos.repository.SaleRepository;

public class POSService {
    private final SaleRepository saleRepository;
    private final CatalogService catalogService;
    private final InventoryService inventoryService;

    public POSService(SaleRepository saleRepository, CatalogService catalogService,
            InventoryService inventoryService) {
        this.saleRepository = Objects.requireNonNull(saleRepository, "SaleRepository tidak boleh null");
        this.catalogService = Objects.requireNonNull(catalogService, "CatalogService tidak boleh null");
        this.inventoryService = Objects.requireNonNull(inventoryService, "InventoryService tidak boleh null");
    }

    // Checkout
    public Sale checkout(CheckoutForm form, Long cashierId) {
        validateCheckout(form);
        if (cashierId == null || cashierId <= 0) {
            throw new IllegalArgumentException("ID kasir tidak valid");
        }
        Sale sale = buildSale(form, cashierId);
        BigDecimal total = sale.getTotal();
        Payment payment = createPayment(form, total);
        return processCheckout(sale, payment);
    }

    // Search Medicine
    public List<Medicine> searchMedicine(String keyword) {
        return catalogService.search(keyword);
    }

    // Validate checkout
    public void validateCheckout(CheckoutForm form) {
        Objects.requireNonNull(form, "Form checkout tidak boleh null");
        form.validateForm();
        for (CheckoutItemForm item : form.getItems()) {
            Medicine medicine = catalogService.findById(item.getMedicineId());

            if (!medicine.isActive()) {
                throw new IllegalArgumentException("Obat" + medicine.getName() + " sudah tidak aktif/ tidak dijual");
            }

            if (medicine.getSellPrice() == null || medicine.getSellPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Harga obat tidak valid: " + medicine.getName());
            }
        }
    }

    // Build sale
    private Sale buildSale(CheckoutForm form, Long cashierId) {
        Sale sale = new Sale(generateTransactionNumber(), cashierId);
        for (CheckoutItemForm item : form.getItems()) {
            Medicine medicine = catalogService.findById(item.getMedicineId());
            SaleItem saleItem = new SaleItem(medicine.getId(), medicine.getName(), item.getQuantity(),
                    medicine.getSellPrice(), BigDecimal.ZERO);
            sale.addItem(saleItem);
        }
        return sale;
    }

    // Calculate Total
    private BigDecimal calculateTotal(List<CheckoutItemForm> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (CheckoutItemForm item : items) {
            Medicine medicine = catalogService.findById(item.getMedicineId());
            BigDecimal subtotal = medicine.getSellPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            total = total.add(subtotal);
        }
        return total;
    }

    // Create payment
    private Payment createPayment(CheckoutForm form, BigDecimal total) {
        if ("CASH".equals(form.getPaymentMethod())) {
            return new CashPayment(form.getCashReceived());
        }

        if ("NON_CASH".equals(form.getPaymentMethod())) {
            return new NonCashPayment(total, form.getPaymentReference());
        }

        throw new IllegalArgumentException("Metode pembayaran tidak dikenali");
    }

    // Generate transaction number
    private String generateTransactionNumber() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomCode = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "TRX-" + date + "-" + randomCode;
    }

    // process chekout
    private Sale processCheckout(Sale sale, Payment payment) {
        Map<Long, Integer> jumlahPerObat = new LinkedHashMap<>();
        for (SaleItem item : sale.getItems()) {
            Long medicineId = item.getMedicineId();
            int jumlahSebelumnya = 0;
            if (jumlahPerObat.containsKey(medicineId)) {
                jumlahSebelumnya = jumlahPerObat.get(medicineId);
            }

            jumlahPerObat.put(medicineId, jumlahSebelumnya + item.getQuantity());
        }

        for (Map.Entry<Long, Integer> entry : jumlahPerObat.entrySet()) {
            inventoryService.validasiStokFEFO(entry.getKey(), entry.getValue());
        }

        sale.applyPayment(payment);
        for (Map.Entry<Long, Integer> entry : jumlahPerObat.entrySet()) {
            inventoryService.kurangiStokFEFO(entry.getKey(), entry.getValue());
        }

        sale.markCompleted();
        return saleRepository.save(sale);
    }
}
