package com.inventory.repository;

import com.inventory.entity.StockMovement;

public interface StockMovementRepository {
    void simpan(StockMovement movement);
    StockMovement cariByIdMovement(String idMovement);
    void tampilkanHistoriBatch(String idBatch);
}