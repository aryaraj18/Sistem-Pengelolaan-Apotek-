package com.inventory.repository;

import com.inventory.entity.StockMovement;
import java.util.List;

public interface StockMovementRepository {
    void simpan(StockMovement movement);

    StockMovement cariByIdMovement(String idMovement);

    List<StockMovement> cariByIdBatch(String idBatch);

    List<StockMovement> findAll();
}