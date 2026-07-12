package com.meridian.pipeline.web.util;

import java.util.List;

/** Direct port of ats-portal's src/lib/reports/csv.ts. Local copy -- no shared library, per project convention. */
public final class CsvUtil {

    private CsvUtil() {
    }

    public static String escape(String v) {
        if (v == null) {
            return "";
        }
        if (v.contains(",") || v.contains("\"") || v.contains("\n")) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }

    public static String toCsv(List<String> headers, List<List<String>> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.join(",", headers.stream().map(CsvUtil::escape).toList()));
        for (List<String> row : rows) {
            sb.append("\n").append(String.join(",", row.stream().map(CsvUtil::escape).toList()));
        }
        return sb.toString();
    }
}
