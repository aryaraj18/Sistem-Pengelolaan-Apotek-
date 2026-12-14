
package com.report.generator;

import com.report.dto.ReportFilter;
import com.report.dto.ReportResult;
import com.report.dto.ReportType;

public abstract class ReportGenerator {
    public final ReportResult generateReport(ReportFilter filter) {
        validateFilter(filter);
        return generateReportData(filter);
    }

    public abstract ReportType getReportType();

    protected abstract ReportResult generateReportData(ReportFilter filter);

    protected void validateFilter(ReportFilter filter) {
        if (filter == null || filter.getStartDate() == null || filter.getEndDate() == null) {
            throw new IllegalArgumentException(
                    "Tanggal awal dan akhir wajib diisi.");
        }

        if (filter.getStartDate().isAfter(filter.getEndDate())) {
            throw new IllegalArgumentException(
                    "Tanggal awal tidak boleh melewati tanggal akhir.");
        }
    }
}
