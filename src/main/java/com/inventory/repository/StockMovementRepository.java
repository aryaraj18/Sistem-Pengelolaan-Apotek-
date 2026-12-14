package com.inventory.repository;

import com.inventory.entity.StockMovement;
import java.util.List;

public interface StockMovementRepository {
    void simpan(StockMovement movement);

    StockMovement cariByIdMovement(String idMovement);

    void tampilkanHistoriBatch(String idBatch);

    List<StockMovement> findAll();
}