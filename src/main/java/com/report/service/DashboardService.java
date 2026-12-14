
package com.report.service;

import com.inventory.entity.StockBatch;

import com.report.dto.DashboardSummary;
import com.report.dto.LowStockAlertRow;
import com.report.dto.ReportFilter;
import com.report.dto.SalesSummary;
import com.report.dto.SalesTrendRow;
import com.report.dto.TopSellingMedicineRow;

import com.report.generator.InventoryReportGenerator;
import com.report.generator.SalesReportGenerator;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class DashboardService {
    private final SalesReportGenerator salesReportGenerator;
    private final InventoryReportGenerator inventoryReportGenerator;

    public DashboardService(SalesReportGenerator salesReportGenerator,
            InventoryReportGenerator inventoryReportGenerator) {
        this.salesReportGenerator = Objects.requireNonNull(salesReportGenerator);
        this.inventoryReportGenerator = Objects.requireNonNull(inventoryReportGenerator);
    }

    public DashboardSummary getDashboardSummary(ReportFilter filter) {
        SalesSummary salesSummary = salesReportGenerator.calculateSalesSummary(filter);
        int lowStockCount = getLowStockAlerts().size();
        int expiringBatchCount = getExpiringSoonAlerts(LocalDate.now(), 30).size();
        return new DashboardSummary(salesSummary, lowStockCount, expiringBatchCount);
    }

    public List<SalesTrendRow> getSalesTrend(ReportFilter filter) {
        return salesReportGenerator.groupSalesByDate(filter);
    }

    public List<TopSellingMedicineRow> getTopSellingMedicines(ReportFilter filter) {
        return salesReportGenerator.calculateTopSellingMedicines(filter);
    }

    public List<LowStockAlertRow> getLowStockAlerts() {
        return inventoryReportGenerator.getLowStockReport();
    }

    public List<StockBatch> getExpiringSoonAlerts(LocalDate today, int daysAhead) {
        return inventoryReportGenerator.getExpiringStockReport(today, daysAhead);
    }

    public long getTransactionCount(ReportFilter filter) {
        return salesReportGenerator.calculateSalesSummary(filter).transactionCount();
    }
}
