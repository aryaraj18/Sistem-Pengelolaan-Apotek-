package com.report.generator;

import com.report.dto.*;
import com.report.input.*;
import java.time.LocalDate;
import java.util.*;
public class InventoryReportGenerator extends ReportGenerator {
    private final StockBatchRepository stockBatchRepository;
    private final StockMovementRepository stockMovementRepository;
    public InventoryReportGenerator(StockBatchRepository batches, StockMovementRepository movements) {
        this.stockBatchRepository = Objects.requireNonNull(batches);
        this.stockMovementRepository = Objects.requireNonNull(movements);
    }
    @Override public ReportType getReportType() { return ReportType.INVENTORY; }
    @Override protected ReportResult generateReportData(ReportFilter filter) {
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("currentStock",getCurrentStockSummary());
        data.put("lowStock",getLowStockReport());
        data.put("expiringWithin30Days",getExpiringStockReport(LocalDate.now(),30));
        data.put("expired",getExpiredStockReport(LocalDate.now()));
        data.put("movements",getMovementSummary(filter));
        return new ReportResult(getReportType(),data);
    }
    public List<StockSummaryRow> getCurrentStockSummary() {
        Map<String,StockSummaryRow> rows = new TreeMap<>();
        LocalDate today = LocalDate.now();
        for (StockBatch b : stockBatchRepository.findAll()) {
            Medicine m = b.medicine(); StockSummaryRow old = rows.get(m.id());
            int total = b.quantity()+(old==null?0:old.totalStock());
            int available = (b.expiryDate()!=null && b.expiryDate().isBefore(today)?0:b.quantity())+(old==null?0:old.sellableStock());
            rows.put(m.id(),new StockSummaryRow(m.id(),m.name(),total,available));
        }
        return List.copyOf(rows.values());
    }
    public List<LowStockAlertRow> getLowStockReport() {
        Map<String,Medicine> medicines = new HashMap<>();
        for (StockBatch b : stockBatchRepository.findAll()) medicines.put(b.medicine().id(),b.medicine());
        List<LowStockAlertRow> rows = new ArrayList<>();
        for (StockSummaryRow row : getCurrentStockSummary()) {
            int minimum = medicines.get(row.medicineId()).minimumStock();
            if (row.sellableStock()<=minimum) rows.add(new LowStockAlertRow(row.medicineId(),row.medicineName(),row.sellableStock(),minimum));
        }
        return List.copyOf(rows);
    }
    public List<StockBatch> getExpiringStockReport(LocalDate today, int daysAhead) {
        Objects.requireNonNull(today,"Tanggal acuan wajib diisi.");
        if (daysAhead<0) throw new IllegalArgumentException("Jumlah hari tidak boleh negatif.");
        LocalDate end = today.plusDays(daysAhead);
        return stockBatchRepository.findAll().stream().filter(b -> b.quantity()>0 && b.expiryDate()!=null && !b.expiryDate().isBefore(today)
            && !b.expiryDate().isAfter(end)).sorted(Comparator.comparing(StockBatch::expiryDate).thenComparing(StockBatch::id)).toList();
    }
    public List<StockBatch> getExpiredStockReport(LocalDate today) {
        Objects.requireNonNull(today,"Tanggal acuan wajib diisi.");
        return stockBatchRepository.findAll().stream().filter(b -> b.quantity()>0 && b.expiryDate()!=null && b.expiryDate().isBefore(today))
            .sorted(Comparator.comparing(StockBatch::expiryDate).thenComparing(StockBatch::id)).toList();
    }
    public List<StockMovementSummaryRow> getMovementSummary(ReportFilter filter) {
        validateFilter(filter);
        Map<String,StockMovementSummaryRow> rows = new TreeMap<>();
        for (StockMovement movement : stockMovementRepository.findAll()) {
            if (movement.date().isBefore(filter.getStartDate()) || movement.date().isAfter(filter.getEndDate())) continue;
            Medicine m = movement.medicine(); StockMovementSummaryRow old = rows.get(m.id());
            long change=movement.quantityChange();
            long in=Math.max(change,0)+(old==null?0:old.incoming());
            long out=Math.max(-change,0)+(old==null?0:old.outgoing());
            rows.put(m.id(),new StockMovementSummaryRow(m.id(),m.name(),in,out,in-out));
        }
        return List.copyOf(rows.values());
    }
}
