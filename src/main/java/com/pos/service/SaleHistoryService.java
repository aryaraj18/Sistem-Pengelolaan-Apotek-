package main.java.com.pos.service;

import main.java.com.pos.entity.Sale;
import main.java.com.pos.repository.SaleRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class SaleHistoryService {
    private final SaleRepository saleRepository;

    public SaleHistoryService(SaleRepository saleRepository) {
        this.saleRepository = Objects.requireNonNull(saleRepository, "SaleRepository tidak boleh null");
    }

    public List<Sale> generateHistory(LocalDateTime startDate, LocalDateTime endDate) {
        Objects.requireNonNull(startDate, "Tanggal awal tidak boleh null");
        Objects.requireNonNull(endDate, "Tanggal akhir tidak boleh null");

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("tanggal awal tidak boleh melewati tanggal akhir");
        }

        return saleRepository.findByDateRange(startDate, endDate);
    }

    public Sale getSaleById(Long saleId) {
        if (saleId == null || saleId <= 0) {
            throw new IllegalArgumentException("ID transaksi tidak valid");
        }
        Sale sale = saleRepository.findById(saleId);

        if (sale == null) {
            throw new IllegalArgumentException("Transaksi dengan ID " + saleId + " tidak ditemukan");
        }
        return sale;
    }

    public Sale findByTransactionNumber(String number) {
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("Nomor transaksi tidak boleh kosong");
        }
        Sale sale = saleRepository.findByTransactionNumber(number.trim());

        if (sale == null) {
            throw new IllegalArgumentException("Transaksi dengan nomor " + number + " tidak ditemukan");
        }
        return sale;
    }

}