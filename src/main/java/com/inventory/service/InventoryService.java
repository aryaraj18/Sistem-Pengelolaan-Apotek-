package com.inventory.service;

import com.inventory.entity.StockBatch;
import com.inventory.entity.StockMovement;
import com.inventory.repository.StockBatchRepository;
import com.inventory.repository.StockMovementRepository;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public class InventoryService {
    private StockBatchRepository stockBatchRepository;
    private StockMovementRepository stockMovementRepository;

    public InventoryService(StockBatchRepository stockBatchRepository, StockMovementRepository stockMovementRepository) {
        this.stockBatchRepository = Objects.requireNonNull(stockBatchRepository, "StockBatchRepository tidak boleh null");
        this.stockMovementRepository = Objects.requireNonNull(stockMovementRepository, "StockMovementRepository tidak boleh null");
    }

    public void terimaStok(String idObat, int jumlah, LocalDate tanggalKedaluwarsa) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah stok masuk harus lebih dari 0");
        }

        String idBatch = "BCH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        StockBatch batchBaru = new StockBatch(idBatch, idObat, jumlah, LocalDate.now(), tanggalKedaluwarsa);
        stockBatchRepository.simpan(batchBaru);

        String idMovement = "MOV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        StockMovement movement = new StockMovement(idMovement, idBatch, jumlah, "MASUK", "Penerimaan stok baru");
        stockMovementRepository.simpan(movement);
    }

    public void sesuaikanStok(String idBatch, int perubahanJumlah, String alasan) {
        StockBatch batch = stockBatchRepository.cariByIdBatch(idBatch);
        if (batch == null) {
            throw new IllegalArgumentException("Batch tidak ditemukan: " + idBatch);
        }

        if (perubahanJumlah > 0) {
            batch.tambahStok(perubahanJumlah);
        } else if (perubahanJumlah < 0) {
            batch.kurangStok(Math.abs(perubahanJumlah));
        }

        stockBatchRepository.perbarui(batch);

        String idMovement = "MOV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        StockMovement movement = new StockMovement(idMovement, idBatch, perubahanJumlah, "PENYESUAIAN", alasan);
        stockMovementRepository.simpan(movement);
    }

    public StockBatch pilihBatchFEFO(String idObat) {
        return stockBatchRepository.cariBatchTersediaFEFO(idObat);
    }

    public void kurangiStokFEFO(String idObat, int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengeluaran harus lebih dari 0");
        }

        int sisaKebutuhan = jumlah;

        while (sisaKebutuhan > 0) {
            StockBatch batchTerdekat = pilihBatchFEFO(idObat);
            if (batchTerdekat == null) {
                throw new IllegalStateException("Stok FEFO tersedia tidak mencukupi untuk obat: " + idObat);
            }

            int diambil = Math.min(batchTerdekat.getJumlahStok(), sisaKebutuhan);
            batchTerdekat.kurangStok(diambil);
            stockBatchRepository.perbarui(batchTerdekat);

            String idMovement = "MOV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            StockMovement movement = new StockMovement(
                    idMovement,
                    batchTerdekat.getIdBatch(),
                    -diambil,
                    "KELUAR_FEFO",
                    "Pengeluaran stok berdasarkan FEFO"
            );
            stockMovementRepository.simpan(movement);

            sisaKebutuhan -= diambil;
        }
    }
}