package com.inventory.entity;

import java.time.LocalDate;

public class StockBatch {
    private String idBatch;
    private Long idObat;
    private int jumlahStok;
    private LocalDate tanggalMasuk;
    private LocalDate tanggalKedaluwarsa;

    public StockBatch(String idBatch, Long idObat, int jumlahStok, LocalDate tanggalMasuk,
            LocalDate tanggalKedaluwarsa) {
        this.idBatch = idBatch;
        this.idObat = java.util.Objects.requireNonNull(idObat, "ID obat tidak boleh null");
        this.jumlahStok = jumlahStok;
        this.tanggalMasuk = tanggalMasuk;
        this.tanggalKedaluwarsa = tanggalKedaluwarsa;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah penambahan stok harus lebih dari 0");
        }
        this.jumlahStok += jumlah;
    }

    public void kurangStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan stok harus lebih dari 0");
        }
        if (this.jumlahStok < jumlah) {
            throw new IllegalStateException("Stok batch tidak mencukupi");
        }
        this.jumlahStok -= jumlah;
    }

    public int getJumlahStok() {
        return jumlahStok;
    }

    public boolean isKedaluwarsa() {
        return tanggalKedaluwarsa != null && LocalDate.now().isAfter(tanggalKedaluwarsa);
    }

    public String getIdBatch() {
        return idBatch;
    }

    public Long getIdObat() {
        return idObat;
    }

    public LocalDate getTanggalMasuk() {
        return tanggalMasuk;
    }

    public LocalDate getTanggalKedaluwarsa() {
        return tanggalKedaluwarsa;
    }
}