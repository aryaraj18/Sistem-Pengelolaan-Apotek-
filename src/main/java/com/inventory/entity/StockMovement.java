package com.inventory.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class StockMovement {
    private String idMovement;
    private String idBatch;
    private int perubahanJumlah;
    private String jenisPergerakan;
    private String alasan;
    private LocalDateTime dibuatPada;

    public StockMovement(String idMovement, String idBatch, int perubahanJumlah, String jenisPergerakan,
            String alasan) {
        this(idMovement, idBatch, perubahanJumlah, jenisPergerakan, alasan, LocalDateTime.now());
    }

    public StockMovement(String idMovement, String idBatch, int perubahanJumlah, String jenisPergerakan, String alasan,
            LocalDateTime dibuatPada) {
        if (dibuatPada == null) {
            throw new IllegalArgumentException("Waktu pergerakan tidak boleh null");
        }

        this.idMovement = idMovement;
        this.idBatch = idBatch;
        this.perubahanJumlah = perubahanJumlah;
        this.jenisPergerakan = jenisPergerakan;
        this.alasan = alasan;
        this.dibuatPada = dibuatPada;
    }

    public int getPerubahanJumlah() {
        return perubahanJumlah;
    }

    public String getJenisPergerakan() {
        return jenisPergerakan;
    }

    public String getDetail() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format("[%s] Batch: %s | %s (%+d) | Alasan: %s | Waktu: %s",
                idMovement, idBatch, jenisPergerakan, perubahanJumlah, alasan, dibuatPada.format(formatter));
    }

    public String getIdMovement() {
        return idMovement;
    }

    public String getIdBatch() {
        return idBatch;
    }

    public String getAlasan() {
        return alasan;
    }

    public LocalDateTime getDibuatPada() {
        return dibuatPada;
    }
}