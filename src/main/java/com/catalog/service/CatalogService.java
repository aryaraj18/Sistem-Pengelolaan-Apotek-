package com.catalog.service;

import com.catalog.entity.Medicine;
import com.catalog.repository.MedicineRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class CatalogService {
    private MedicineRepository medicineRepository;

    public CatalogService(MedicineRepository medicineRepository) {
        this.medicineRepository = Objects.requireNonNull(medicineRepository, "MedicineRepository tidak boleh null");
    }

    public List<Medicine> findAll() {
        return medicineRepository.findAll();
    }

    public Medicine findById(Long id) {
        Objects.requireNonNull(id, "ID obat tidak boleh null");
        Optional<Medicine> result = medicineRepository.findById(id);
        if (result.isEmpty()) {
            throw new IllegalArgumentException("Obat dengan ID " + id + " tidak ditemukan");
        }
        return result.get();
    }

    public List<Medicine> search(String query) {
        if (query == null || query.isBlank()) {
            return medicineRepository.findAll();
        }
        return medicineRepository.search(query.trim());
    }

    public List<Medicine> findActive() {
        return medicineRepository.findByActiveTrue();
    }

    public Medicine create(Medicine med) {
        validate(med);
        ensureUniqueCode(med);

        med.setCreatedAt(LocalDateTime.now());
        med.setUpdatedAt(LocalDateTime.now());
        return medicineRepository.save(med);
    }
    
        public void delete(Long id) {
        findById(id);
        medicineRepository.delete(id);
    }
    
    public Medicine update(Long id, Medicine med) {
        Medicine existing = findById(id);
        med.setId(id);

        validate(med);
        ensureUniqueCode(med);

        existing.setCode(med.getCode());
        existing.setName(med.getName());
        existing.setCategory(med.getCategory());
        existing.setUnit(med.getUnit());
        existing.changePrice(med.getSellPrice());
        existing.setMinimumStock(med.getMinimumStock());
        existing.setDescription(med.getDescription());
        existing.setUpdatedAt(LocalDateTime.now());

        return medicineRepository.save(existing);
    }

    public void deactivate(Long id) {
        Medicine med = findById(id);
        med.deactivate();
        medicineRepository.save(med);
    }

    public void activate(Long id) {
        Medicine med = findById(id);
        med.activate();
        medicineRepository.save(med);
    }

    private void validate(Medicine med) {
        Objects.requireNonNull(med, "Data obat tidak boleh null");

        if (med.getCode() == null || med.getCode().isBlank()) {
            throw new IllegalArgumentException("Kode obat tidak boleh kosong");
        }
        if (med.getName() == null || med.getName().isBlank()) {
            throw new IllegalArgumentException("Nama obat tidak boleh kosong");
        }
        if (med.getCategory() == null || med.getCategory().isBlank()) {
            throw new IllegalArgumentException("Kategori obat tidak boleh kosong");
        }
        if (med.getUnit() == null || med.getUnit().isBlank()) {
            throw new IllegalArgumentException("Satuan obat tidak boleh kosong");
        }
        if (med.getSellPrice() == null || med.getSellPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Harga jual tidak boleh null atau negatif");
        }
        if (med.getMinimumStock() < 0) {
            throw new IllegalArgumentException("Stok minimum tidak boleh negatif");
        }
    }

    private void ensureUniqueCode(Medicine med) {
        Optional<Medicine> existing = medicineRepository.findByCode(med.getCode());
        if (existing.isPresent()) {
            if (med.getId() == null || !existing.get().getId().equals(med.getId())) {
                throw new IllegalArgumentException("Kode obat '" + med.getCode() + "' sudah terdaftar");
            }
        }
    }
}