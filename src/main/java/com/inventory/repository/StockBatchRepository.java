package com.inventory.repository;

import com.inventory.entity.StockBatch;
import java.util.List;

public interface StockBatchRepository {
    void simpan(StockBatch batch);

    StockBatch cariByIdBatch(String idBatch);

    StockBatch cariBatchTersediaFEFO(String idObat);

    void perbarui(StockBatch batch);

    List<StockBatch> findAll();
}