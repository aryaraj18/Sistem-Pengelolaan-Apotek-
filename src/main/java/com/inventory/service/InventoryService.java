package com.inventory.service;

import com.inventory.entity.StockBatch;
import com.inventory.entity.StockMovement;
import com.inventory.repository.StockBatchRepository;
import com.inventory.repository.StockMovementRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public class InventoryService {
    private StockBatchRepository stockBatchRepository;
    private StockMovementRepository stockMovementRepository;

    public InventoryService(StockBatchRepository stockBatchRepository,
            StockMovementRepository stockMovementRepository) {
        this.stockBatchRepository = Objects.requireNonNull(stockBatchRepository,
                "StockBatchRepository tidak boleh null");
        this.stockMovementRepository = Objects.requireNonNull(stockMovementRepository,
                "StockMovementRepository tidak boleh null");
    }

    public void terimaStok(Long idObat, int jumlah, LocalDate tanggalKedaluwarsa) {
        if (idObat == null || idObat <= 0) {
            throw new IllegalArgumentException("ID obat tidak valid");
        }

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
        if (idBatch == null || idBatch.isBlank()) {
            throw new IllegalArgumentException("ID batch tidak boleh kosong");
        }

        if (perubahanJumlah == 0) {
            throw new IllegalArgumentException("Perubahan stok tidak boleh 0");
        }

        if (perubahanJumlah == Integer.MIN_VALUE) {
            throw new IllegalArgumentException("Jumlah perubahan stok tidak valid");
        }

        if (alasan == null || alasan.isBlank()) {
            throw new IllegalArgumentException("Alasan penyesuaian tidak boleh kosong");
        }

        StockBatch batch = stockBatchRepository.cariByIdBatch(idBatch);

        if (batch == null) {
            throw new IllegalArgumentException("Batch tidak ditemukan: " + idBatch);
        }

        StockMovement movement = new StockMovement("MOV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                idBatch, perubahanJumlah, "PENYESUAIAN", alasan.trim());

        if (perubahanJumlah > 0) {
            batch.tambahStok(perubahanJumlah);
        } else {
            batch.kurangStok(-perubahanJumlah);
        }

        stockBatchRepository.perbarui(batch);
        stockMovementRepository.simpan(movement);
    }

    public StockBatch pilihBatchFEFO(Long idObat) {
        if (idObat == null || idObat <= 0) {
            throw new IllegalArgumentException("ID obat tidak valid");
        }

        return stockBatchRepository.cariBatchTersediaFEFO(idObat);
    }

    public void kurangiStokFEFO(Long idObat, int jumlah) {
        validasiStokFEFO(idObat, jumlah);
        int sisaKebutuhan = jumlah;
        while (sisaKebutuhan > 0) {
            StockBatch batchTerdekat = pilihBatchFEFO(idObat);
            if (batchTerdekat == null || batchTerdekat.isKedaluwarsa() || batchTerdekat.getJumlahStok() <= 0) {
                throw new IllegalStateException("Batch FEFO tidak ditemukan untuk obat: " + idObat);
            }

            int diambil = Math.min(batchTerdekat.getJumlahStok(), sisaKebutuhan);
            batchTerdekat.kurangStok(diambil);
            stockBatchRepository.perbarui(batchTerdekat);
            String idMovement = "MOV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            StockMovement movement = new StockMovement(idMovement, batchTerdekat.getIdBatch(), -diambil, "KELUAR_FEFO",
                    "Pengeluaran stok berdasarkan FEFO");
            stockMovementRepository.simpan(movement);
            sisaKebutuhan -= diambil;
        }
    }

    public void validasiStokFEFO(Long idObat, int jumlah) {
        if (idObat == null || idObat <= 0) {
            throw new IllegalArgumentException("ID obat tidak valid");
        }

        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengeluaran harus lebih dari 0");
        }

        int totalStokTersedia = 0;
        for (StockBatch batch : stockBatchRepository.findAll()) {
            if (batch != null && idObat.equals(batch.getIdObat()) && !batch.isKedaluwarsa()
                    && batch.getJumlahStok() > 0) {
                totalStokTersedia += batch.getJumlahStok();
            }
        }

        if (totalStokTersedia < jumlah) {
            throw new IllegalStateException("Stok FEFO tidak mencukupi untuk obat: " + idObat);
        }
    }

    public List<StockMovement> cariHistoriByObat(Long idObat) {
        if (idObat == null || idObat <= 0) {
            throw new IllegalArgumentException("ID obat tidak valid");
        }

        List<StockMovement> history = new ArrayList<>();
        for (StockBatch batch : stockBatchRepository.findAll()) {
            if (idObat.equals(batch.getIdObat())) {
                List<StockMovement> movements = stockMovementRepository.cariByIdBatch(batch.getIdBatch());
                if (movements != null) {
                    history.addAll(movements);
                }
            }
        }

        history.sort(Comparator.comparing(StockMovement::getDibuatPada).reversed());
        return history;
    }

    public List<StockBatch> cariSemuaBatch() {
        return stockBatchRepository.findAll();
    }

    public List<StockBatch> cariBatchByObat(Long idObat) {
        if (idObat == null || idObat <= 0) {
            throw new IllegalArgumentException("ID obat tidak valid");
        }

        List<StockBatch> result = new ArrayList<>();
        for (StockBatch batch : stockBatchRepository.findAll()) {
            if (idObat.equals(batch.getIdObat())) {
                result.add(batch);
            }
        }
        return result;
    }
}