package org.jujutsu.archive.report;

import org.jujutsu.archive.model.Mission;

import java.util.List;

/**
 * Стратегия формирования отчёта (паттерн Strategy + Decorator).
 * Возвращает список секций, который Thymeleaf-шаблон затем рендерит.
 */
public interface MissionReport {
    String getTitle();
    List<ReportSection> build(Mission mission);
}
