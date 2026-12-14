package com.report.dto;

import java.util.*;
/** Wadah hasil; tiap section berisi DTO, bukan HTML. */
public record ReportResult(ReportType type, Map<String, Object> sections) {
    public ReportType getReportType() { return type; }
    public Map<String,Object> getData() { return sections; }
    public ReportResult { Objects.requireNonNull(type); sections = Collections.unmodifiableMap(new LinkedHashMap<>(sections)); }
}
