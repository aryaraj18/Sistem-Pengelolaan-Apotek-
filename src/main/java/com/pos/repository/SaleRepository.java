package main.java.com.pos.repository;

import main.java.com.pos.entity.*;
import java.time.LocalDateTime;
import java.util.List;

//interface awal
public interface SaleRepository {
    Sale save(Sale sale);

    Sale findById(Long id);

    Sale findByTransactionNumber(String transactionNumber);

    List<Sale> findByDateRange(LocalDateTime startDate, LocalDateTime endDate);
}