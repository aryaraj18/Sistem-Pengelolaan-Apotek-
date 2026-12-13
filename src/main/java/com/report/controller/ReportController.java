package com.report.controller;

import com.report.dto.*;
import com.report.generator.*;
import com.report.service.*;
import java.time.LocalDate;
import java.util.Objects;
/** Controller biasa untuk demo; belum controller HTTP Spring. */
public class ReportController {
    private final DashboardService dashboardService;
    private final SalesReportGenerator salesReportGenerator;
    private final InventoryReportGenerator inventoryReportGenerator;
    public ReportController(DashboardService dashboard,SalesReportGenerator sales,InventoryReportGenerator inventory) {
        dashboardService=Objects.requireNonNull(dashboard); salesReportGenerator=Objects.requireNonNull(sales);
        inventoryReportGenerator=Objects.requireNonNull(inventory);
    }
    public String showDashboard(Model model) {
        LocalDate today=LocalDate.now();
        ReportFilter filter=new ReportFilter(today.minusDays(6),today);
        model.addAttribute("period",filter);
        model.addAttribute("summary",dashboardService.getDashboardSummary(filter));
        model.addAttribute("trend",dashboardService.getSalesTrend(filter));
        model.addAttribute("topMedicines",dashboardService.getTopSellingMedicines(filter));
        model.addAttribute("lowStock",dashboardService.getLowStockAlerts());
        model.addAttribute("expiring",dashboardService.getExpiringSoonAlerts(today,30));
        model.addAttribute("transactionCount",dashboardService.getTransactionCount(filter));
        return "dashboard";
    }
    public String showSalesReport(ReportFilter filter,Model model) {
        model.addAttribute("report",salesReportGenerator.generateReport(filter)); return "reports/sales";
    }
    public String showInventoryReport(ReportFilter filter,Model model) {
        model.addAttribute("report",inventoryReportGenerator.generateReport(filter)); return "reports/inventory";
    }
}
