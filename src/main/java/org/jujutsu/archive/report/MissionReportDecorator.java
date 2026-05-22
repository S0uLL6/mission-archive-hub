package org.jujutsu.archive.report;

import org.jujutsu.archive.model.Mission;

import java.util.List;

/**
 * Базовый декоратор отчёта (паттерн Decorator).
 * Декораторы могут вкладываться: new StatisticsDecorator(new SummaryReport()).
 */
public abstract class MissionReportDecorator implements MissionReport {

    protected final MissionReport wrapped;

    protected MissionReportDecorator(MissionReport wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public String getTitle() { return wrapped.getTitle(); }

    @Override
    public abstract List<ReportSection> build(Mission mission);
}
