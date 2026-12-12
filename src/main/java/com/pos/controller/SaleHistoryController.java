package main.java.com.pos.controller;

import main.java.com.pos.entity.Sale;
import main.java.com.pos.service.SaleHistoryService;
import main.java.com.pos.service.ReceiptService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class SaleHistoryController {
    private final SaleHistoryService historyService;
    private final ReceiptService receiptService;

    public SaleHistoryController(SaleHistoryService historyService, ReceiptService receiptService) {
        this.historyService = Objects.requireNonNull(historyService, "SaleHistoryService tidak boleh null");
        this.receiptService = Objects.requireNonNull(receiptService, "ReceiptService tidak boleh null");
    }

    public List<Sale> dispSales(LocalDateTime startDate, LocalDateTime endDate) {
        return historyService.generateHistory(startDate, endDate);
    }

    public Sale showSaleDetail(Long saleId) {
        return historyService.getSaleById(saleId);
    }

    public Sale searchByTransactionNumber(String number) {
        return historyService.findByTransactionNumber(number);
    }

    public String showReceipt(Long saleId) {
        Sale sale = historyService.getSaleById(saleId);
        return receiptService.formatReceipt(sale);
    }
}