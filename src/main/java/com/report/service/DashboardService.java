package com.report.service;

import com.report.dto.*;
import com.report.input.*;
import com.report.generator.*;
import java.time.LocalDate;
import java.util.*;
public class DashboardService {
    private final SalesReportGenerator salesReportGenerator;
    private final InventoryReportGenerator inventoryReportGenerator;
    public DashboardService(SalesReportGenerator sales, InventoryReportGenerator inventory) {
        salesReportGenerator=Objects.requireNonNull(sales); inventoryReportGenerator=Objects.requireNonNull(inventory);
    }
    public DashboardSummary getDashboardSummary(ReportFilter filter) {
        return new DashboardSummary(salesReportGenerator.calculateSalesSummary(filter),getLowStockAlerts().size(),
            getExpiringSoonAlerts(LocalDate.now(),30).size());
    }
    public List<SalesTrendRow> getSalesTrend(ReportFilter filter) { return salesReportGenerator.groupSalesByDate(filter); }
    public List<TopSellingMedicineRow> getTopSellingMedicines(ReportFilter filter) { return salesReportGenerator.calculateTopSellingMedicines(filter); }
    public List<LowStockAlertRow> getLowStockAlerts() { return inventoryReportGenerator.getLowStockReport(); }
    public List<StockBatch> getExpiringSoonAlerts(LocalDate today,int daysAhead) { return inventoryReportGenerator.getExpiringStockReport(today,daysAhead); }
    public long getTransactionCount(ReportFilter filter) { return salesReportGenerator.calculateSalesSummary(filter).transactionCount(); }
}
