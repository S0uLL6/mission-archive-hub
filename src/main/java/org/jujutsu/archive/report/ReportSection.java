package org.jujutsu.archive.report;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Секция отчёта = заголовок карточки + упорядоченный набор пар «ключ → значение».
 * Дополнительно может содержать таблицу (для участников, техник, таймлайна).
 */
public class ReportSection {

    private final String title;
    private final Map<String, String> rows = new LinkedHashMap<>();
    private List<String> tableHeaders;
    private List<List<String>> tableRows;

    public ReportSection(String title) {
        this.title = title;
    }

    public ReportSection addRow(String key, String value) {
        rows.put(key, value == null || value.isBlank() ? "—" : value);
        return this;
    }

    public ReportSection withTable(List<String> headers, List<List<String>> rows) {
        this.tableHeaders = headers;
        this.tableRows = rows;
        return this;
    }

    public String getTitle() { return title; }
    public Map<String, String> getRows() { return rows; }
    public List<String> getTableHeaders() { return tableHeaders; }
    public List<List<String>> getTableRows() { return tableRows; }
    public boolean isHasTable() { return tableHeaders != null && !tableHeaders.isEmpty(); }

    public static ReportSection of(String title) { return new ReportSection(title); }

    public static List<List<String>> emptyTable() { return new ArrayList<>(); }
}
