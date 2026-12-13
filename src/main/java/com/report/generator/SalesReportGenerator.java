package com.report.generator;

import com.report.dto.*;
import com.report.input.*;
import java.math.BigDecimal;
import java.util.*;
import java.time.LocalDate;
public class SalesReportGenerator extends ReportGenerator {
    private final SaleRepository saleRepository;
    public SalesReportGenerator(SaleRepository saleRepository) {
        this.saleRepository = Objects.requireNonNull(saleRepository);
    }
    @Override public ReportType getReportType() { return ReportType.SALES; }
    @Override protected ReportResult generateReportData(ReportFilter filter) {
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("summary", calculateSalesSummary(filter));
        data.put("trend", groupSalesByDate(filter));
        data.put("topMedicines", calculateTopSellingMedicines(filter));
        return new ReportResult(getReportType(), data);
    }
    public SalesSummary calculateSalesSummary(ReportFilter filter) {
        validateFilter(filter);
        BigDecimal total = BigDecimal.ZERO; long count = 0;
        for (Sale sale : saleRepository.findAll()) {
            if (sale.date().isBefore(filter.getStartDate()) || sale.date().isAfter(filter.getEndDate())) continue;
            count++;
            for (SaleItem item : sale.items())
                total = total.add(item.netAmount());
        }
        return new SalesSummary(total, count);
    }
    public List<SalesTrendRow> groupSalesByDate(ReportFilter filter) {
        validateFilter(filter);
        Map<LocalDate,BigDecimal> totals = new TreeMap<>();
        for (Sale sale : saleRepository.findAll()) {
            if (sale.date().isBefore(filter.getStartDate()) || sale.date().isAfter(filter.getEndDate())) continue;
            BigDecimal total = BigDecimal.ZERO;
            for (SaleItem item : sale.items()) total = total.add(item.netAmount());
            totals.merge(sale.date(), total, BigDecimal::add);
        }
        return totals.entrySet().stream().map(e -> new SalesTrendRow(e.getKey(),e.getValue())).toList();
    }
    public List<TopSellingMedicineRow> calculateTopSellingMedicines(ReportFilter filter) {
        validateFilter(filter);
        Map<String,TopSellingMedicineRow> rows = new HashMap<>();
        for (Sale sale : saleRepository.findAll()) {
            if (sale.date().isBefore(filter.getStartDate()) || sale.date().isAfter(filter.getEndDate())) continue;
            for (SaleItem item : sale.items()) {
                Medicine m = item.medicine(); TopSellingMedicineRow old = rows.get(m.id());
                rows.put(m.id(), new TopSellingMedicineRow(m.id(),m.name(),item.quantity()+(old==null?0:old.quantitySold())));
            }
        }
        return rows.values().stream().sorted(Comparator.comparingInt(TopSellingMedicineRow::quantitySold).reversed()
            .thenComparing(TopSellingMedicineRow::medicineId)).toList();
    }
}
