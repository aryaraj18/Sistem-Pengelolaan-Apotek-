package com.report.generator;

import com.catalog.entity.Medicine;
import com.catalog.service.CatalogService;
import com.inventory.entity.StockBatch;
import com.inventory.entity.StockMovement;
import com.inventory.repository.StockBatchRepository;
import com.inventory.repository.StockMovementRepository;
import com.report.dto.*;

import java.time.LocalDate;
import java.util.*;

public class InventoryReportGenerator extends ReportGenerator {
    private final StockBatchRepository stockBatchRepository;
    private final StockMovementRepository stockMovementRepository;
    private final CatalogService catalogService;

    public InventoryReportGenerator(StockBatchRepository batches, StockMovementRepository movements,
            CatalogService catalogService) {
        this.stockBatchRepository = Objects.requireNonNull(batches);
        this.stockMovementRepository = Objects.requireNonNull(movements);
        this.catalogService = Objects.requireNonNull(catalogService);
    }

    @Override
    public ReportType getReportType() {
        return ReportType.INVENTORY;
    }

    @Override
    protected ReportResult generateReportData(ReportFilter filter) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("currentStock", getCurrentStockSummary());
        data.put("lowStock", getLowStockReport());
        data.put("expiringWithin30Days", getExpiringStockReport(LocalDate.now(), 30));
        data.put("expired", getExpiredStockReport(LocalDate.now()));
        data.put("movements", getMovementSummary(filter));
        return new ReportResult(getReportType(), data);
    }

    public List<StockSummaryRow> getCurrentStockSummary() {
        Map<String, StockSummaryRow> rows = new TreeMap<>();
        LocalDate today = LocalDate.now();
        for (Medicine medicine : catalogService.findAll()) {
            String medicineId = String.valueOf(medicine.getId());
            rows.put(medicineId, new StockSummaryRow(medicineId, medicine.getName(), 0, 0));
        }

        for (StockBatch batch : stockBatchRepository.findAll()) {
            Medicine medicine = findMedicine(batch);
            String medicineId = String.valueOf(medicine.getId());
            StockSummaryRow old = rows.get(medicineId);
            int total = old == null ? 0 : old.totalStock();
            int available = old == null ? 0 : old.sellableStock();
            int batchAvailable = batch.getJumlahStok();
            if (batch.getTanggalKedaluwarsa() != null && batch.getTanggalKedaluwarsa().isBefore(today)) {
                batchAvailable = 0;
            }

            rows.put(medicineId, new StockSummaryRow(
                    medicineId,
                    medicine.getName(),
                    total + batch.getJumlahStok(),
                    available + batchAvailable));
        }
        return new ArrayList<>(rows.values());
    }

    public List<LowStockAlertRow> getLowStockReport() {
        List<LowStockAlertRow> rows = new ArrayList<>();
        for (StockSummaryRow stock : getCurrentStockSummary()) {
            Medicine medicine = catalogService.findById(Long.valueOf(stock.medicineId()));
            int minimumStock = medicine.getMinimumStock();
            if (stock.sellableStock() <= minimumStock) {
                rows.add(new LowStockAlertRow(
                        stock.medicineId(),
                        stock.medicineName(),
                        stock.sellableStock(),
                        minimumStock));
            }
        }
        return rows;
    }

    public List<StockBatch> getExpiringStockReport(LocalDate today, int daysAhead) {
        Objects.requireNonNull(today);
        if (daysAhead < 0) {
            throw new IllegalArgumentException(
                    "Jumlah hari tidak boleh negatif");
        }

        LocalDate endDate = today.plusDays(daysAhead);
        List<StockBatch> result = new ArrayList<>();
        for (StockBatch batch : stockBatchRepository.findAll()) {
            LocalDate expiry = batch.getTanggalKedaluwarsa();
            if (batch.getJumlahStok() > 0 && expiry != null && !expiry.isBefore(today) && !expiry.isAfter(endDate)) {
                result.add(batch);
            }
        }
        result.sort(Comparator.comparing(StockBatch::getTanggalKedaluwarsa).thenComparing(StockBatch::getIdBatch));
        return result;
    }

    public List<StockBatch> getExpiredStockReport(LocalDate today) {
        Objects.requireNonNull(today);
        List<StockBatch> result = new ArrayList<>();
        for (StockBatch batch : stockBatchRepository.findAll()) {
            LocalDate expiry = batch.getTanggalKedaluwarsa();
            if (batch.getJumlahStok() > 0 && expiry != null && expiry.isBefore(today)) {
                result.add(batch);
            }
        }

        result.sort(Comparator.comparing(StockBatch::getTanggalKedaluwarsa).thenComparing(StockBatch::getIdBatch));
        return result;
    }

    public List<StockMovementSummaryRow> getMovementSummary(ReportFilter filter) {
        validateFilter(filter);
        Map<String, StockMovementSummaryRow> rows = new TreeMap<>();
        for (StockMovement movement : stockMovementRepository.findAll()) {
            LocalDate movementDate = movement.getDibuatPada().toLocalDate();

            if (movementDate.isBefore(filter.getStartDate()) || movementDate.isAfter(filter.getEndDate())) {
                continue;
            }

            StockBatch batch = stockBatchRepository.cariByIdBatch(movement.getIdBatch());
            if (batch == null) {
                continue;
            }

            Medicine medicine = findMedicine(batch);
            String medicineId = String.valueOf(medicine.getId());
            StockMovementSummaryRow old = rows.get(medicineId);

            long incoming = old == null ? 0 : old.incoming();
            long outgoing = old == null ? 0 : old.outgoing();
            long change = movement.getPerubahanJumlah();

            incoming += Math.max(change, 0);
            outgoing += Math.max(-change, 0);

            rows.put(medicineId, new StockMovementSummaryRow(medicineId, medicine.getName(), incoming, outgoing,
                    incoming - outgoing));
        }
        return new ArrayList<>(rows.values());
    }

    private Medicine findMedicine(StockBatch batch) {
        try {
            Long medicineId = Long.valueOf(batch.getIdObat());
            return catalogService.findById(medicineId);
        } catch (NumberFormatException exception) {
            throw new IllegalStateException(
                    "ID obat tidak valid: " + batch.getIdObat(),
                    exception);
        }
    }
}