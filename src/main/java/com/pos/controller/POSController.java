package main.java.com.pos.controller;

import main.java.com.catalog.entity.Medicine;
import main.java.com.pos.dto.CheckoutForm;
import main.java.com.pos.entity.Sale;
import main.java.com.pos.service.POSService;

import java.util.List;
import java.util.Objects;

public class POSController {
    private final POSService posService;
    private final Long cashierId;

    public POSController(POSService posService, Long cashierId) {
        this.posService = Objects.requireNonNull(posService, "POSService tidak boleh null");
        if (cashierId == null || cashierId <= 0) {
            throw new IllegalArgumentException("ID kasir invalid");
        }
        this.cashierId = cashierId;
    }

    // tampilkan POS
    public String showPOS() {
        return "pos/index";
    }

    public List<Medicine> searMedicine(String key) {
        return posService.searMedicine(key);
    }

    public String checkout(CheckoutForm form) {
        Objects.requireNonNull(form, "Form tidak boleh kosong");
        Sale sale = posService.checkout(form, cashierId);
        if (sale.getId() == null) {
            throw new IllegalArgumentException("Transaksi berhasil diproses tetapi ID belum ada");
        }

        return "redirect:/pos/checkout-result?saleId=" + sale.getId();
    }

    // tampilkan halaman hasil checkout
    public String showCheckoutResult(Long saleId) {
        if (saleId == null || saleId <= 0) {
            throw new IllegalArgumentException("ID transaksi invalid");
        }

        return "pos/checkout-result";
    }
}