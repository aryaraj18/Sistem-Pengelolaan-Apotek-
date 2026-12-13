package com.report.dto;

import java.time.LocalDate;

public class ReportFilter {
    private LocalDate startDate;
    private LocalDate endDate;

    public ReportFilter() {}
    public ReportFilter(LocalDate startDate, LocalDate endDate) {
        this.startDate = startDate;
        this.endDate = endDate;
    }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setStartDate(LocalDate date) { startDate = date; }
    public void setEndDate(LocalDate date) { endDate = date; }
    @Override public String toString() { return startDate + " sampai " + endDate; }
}
