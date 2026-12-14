
package com.report.controller;

import com.report.dto.DashboardSummary;
import com.report.dto.ReportFilter;
import com.report.dto.ReportResult;
import com.report.generator.InventoryReportGenerator;
import com.report.generator.SalesReportGenerator;
import com.report.service.DashboardService;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class ReportController {
    private final DashboardService dashboardService;
    private final SalesReportGenerator salesReportGenerator;
    private final InventoryReportGenerator inventoryReportGenerator;

    public ReportController(DashboardService dashboardService, SalesReportGenerator salesReportGenerator,
            InventoryReportGenerator inventoryReportGenerator) {
        this.dashboardService = Objects.requireNonNull(dashboardService);
        this.salesReportGenerator = Objects.requireNonNull(salesReportGenerator);
        this.inventoryReportGenerator = Objects.requireNonNull(inventoryReportGenerator);
    }

    public Map<String, Object> showDashboard() {
        LocalDate today = LocalDate.now();
        ReportFilter filter = new ReportFilter(today.minusDays(6), today);
        Map<String, Object> data = new LinkedHashMap<>();
        DashboardSummary summary = dashboardService.getDashboardSummary(filter);

        data.put("period", filter);
        data.put("summary", summary);
        data.put("trend", dashboardService.getSalesTrend(filter));
        data.put("topMedicines", dashboardService.getTopSellingMedicines(filter));
        data.put("lowStock", dashboardService.getLowStockAlerts());
        data.put("expiring", dashboardService.getExpiringSoonAlerts(today, 30));
        data.put("transactionCount", summary.sales().transactionCount());

        return data;
    }

    public ReportResult showSalesReport(ReportFilter filter) {
        return salesReportGenerator.generateReport(filter);
    }

    public ReportResult showInventoryReport(ReportFilter filter) {
        return inventoryReportGenerator.generateReport(filter);
    }
}
