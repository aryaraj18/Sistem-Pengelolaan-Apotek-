package main.java.com.catalog.repository;

import main.java.com.catalog.entity.Medicine;
import java.util.List;
import java.util.Optional;

public interface MedicineRepository {
    Optional<Medicine> findByCode(String code);

    boolean existsByCode(String code);

    List<Medicine> search(String keywords);

    List<Medicine> findByActiveTrue();

    List<Medicine> findAll();

    Optional<Medicine> findById(Long id);

    Medicine save(Medicine medicine);
}