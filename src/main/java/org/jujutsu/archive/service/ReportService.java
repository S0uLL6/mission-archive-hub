package org.jujutsu.archive.service;

import org.jujutsu.archive.model.Mission;
import org.jujutsu.archive.report.*;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Собирает отчёт по миссии в зависимости от выбранного типа и опции
 * "включить расширенную статистику".
 */
@Service
public class ReportService {

    public enum ReportType {
        SUMMARY("Краткое резюме"),
        DETAILED("Полный отчёт"),
        RISK("Отчёт по рискам");

        private final String title;
        ReportType(String title) { this.title = title; }
        public String getTitle() { return title; }
    }

    public List<ReportSection> generate(Mission m, ReportType type, boolean includeStatistics) {
        MissionReport base = switch (type) {
            case SUMMARY  -> new SummaryReport();
            case DETAILED -> new DetailedReport();
            case RISK     -> new RiskReport();
        };
        MissionReport report = includeStatistics ? new StatisticsDecorator(base) : base;
        return report.build(m);
    }
}
