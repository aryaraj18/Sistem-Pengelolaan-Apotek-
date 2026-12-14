
package com.report.generator;

import com.pos.entity.Sale;
import com.pos.entity.SaleItem;
import com.pos.repository.SaleRepository;

import com.report.dto.ReportFilter;
import com.report.dto.ReportResult;
import com.report.dto.ReportType;
import com.report.dto.SalesSummary;
import com.report.dto.SalesTrendRow;
import com.report.dto.TopSellingMedicineRow;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

public class SalesReportGenerator extends ReportGenerator {
    private final SaleRepository saleRepository;

    public SalesReportGenerator(SaleRepository saleRepository) {
        this.saleRepository = Objects.requireNonNull(saleRepository);
    }

    @Override
    public ReportType getReportType() {
        return ReportType.SALES;
    }

    @Override
    protected ReportResult generateReportData(ReportFilter filter) {
        Map<String, Object> data = new LinkedHashMap<>();

        data.put("summary", calculateSalesSummary(filter));
        data.put("trend", groupSalesByDate(filter));
        data.put("topMedicines", calculateTopSellingMedicines(filter));

        return new ReportResult(getReportType(), data);
    }

    public SalesSummary calculateSalesSummary(ReportFilter filter) {
        validateFilter(filter);
        BigDecimal totalSales = BigDecimal.ZERO;
        long transactionCount = 0;

        for (Sale sale : getSales(filter)) {
            if (!sale.isCompleted() || sale.isCancelled()) {
                continue;
            }
            totalSales = totalSales.add(sale.getTotal());
            transactionCount++;
        }
        return new SalesSummary(totalSales, transactionCount);
    }

    public List<SalesTrendRow> groupSalesByDate(ReportFilter filter) {
        validateFilter(filter);
        Map<LocalDate, BigDecimal> dailySales = new TreeMap<>();
        for (Sale sale : getSales(filter)) {
            if (!sale.isCompleted() || sale.isCancelled()) {
                continue;
            }
            LocalDate saleDate = sale.getCreatedAt().toLocalDate();
            dailySales.merge(saleDate, sale.getTotal(), BigDecimal::add);
        }

        List<SalesTrendRow> result = new ArrayList<>();
        for (Map.Entry<LocalDate, BigDecimal> entry : dailySales.entrySet()) {
            result.add(new SalesTrendRow(entry.getKey(), entry.getValue()));
        }
        return result;
    }

    public List<TopSellingMedicineRow> calculateTopSellingMedicines(ReportFilter filter) {
        validateFilter(filter);
        Map<String, TopSellingMedicineRow> rows = new TreeMap<>();
        for (Sale sale : getSales(filter)) {
            if (!sale.isCompleted() || sale.isCancelled()) {
                continue;
            }
            for (SaleItem item : sale.getItems()) {
                String medicineId = String.valueOf(item.getMedicineId());
                TopSellingMedicineRow oldRow = rows.get(medicineId);
                int quantity = item.getQuantity();
                if (oldRow != null) {
                    quantity += oldRow.quantitySold();
                }

                rows.put(medicineId, new TopSellingMedicineRow(medicineId, item.getMedicineNameSnapshot(), quantity));
            }
        }

        List<TopSellingMedicineRow> result = new ArrayList<>(rows.values());
        result.sort(Comparator.comparingInt(TopSellingMedicineRow::quantitySold).reversed()
                .thenComparing(TopSellingMedicineRow::medicineId));

        return result;
    }

    private List<Sale> getSales(ReportFilter filter) {
        return saleRepository.findByDateRange(filter.getStartDate().atStartOfDay(),
                filter.getEndDate().atTime(LocalTime.MAX));
    }
}
