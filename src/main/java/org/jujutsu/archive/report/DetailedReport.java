package org.jujutsu.archive.report;

import org.jujutsu.archive.model.*;

import java.util.ArrayList;
import java.util.List;

/** Полный отчёт: все доступные блоки миссии. */
public class DetailedReport implements MissionReport {

    @Override
    public String getTitle() { return "Полный отчёт"; }

    @Override
    public List<ReportSection> build(Mission m) {
        List<ReportSection> out = new ArrayList<>();

        out.add(ReportSection.of("Общая информация")
                .addRow("ID миссии", m.getMissionId())
                .addRow("Дата", m.getDate())
                .addRow("Локация", m.getLocation())
                .addRow("Исход", m.getOutcome())
                .addRow("Ущерб", Money.format(m.getDamageCost()))
                .addRow("Время операции", m.getMissionAge()));

        out.add(ReportSection.of("Проклятие")
                .addRow("Название", m.getCurse() != null ? m.getCurse().getName() : null)
                .addRow("Уровень угрозы", m.getCurse() != null ? m.getCurse().getThreatLevel() : null));

        // Участники операции
        ReportSection sorcerers = ReportSection.of("Участники операции");
        List<List<String>> sRows = new ArrayList<>();
        if (m.getSorcerers() != null) {
            for (Sorcerer s : m.getSorcerers()) sRows.add(List.of(safe(s.getName()), safe(s.getRank())));
        }
        sorcerers.withTable(List.of("Имя", "Ранг"), sRows);
        out.add(sorcerers);

        // Применённые техники
        ReportSection techniques = ReportSection.of("Применённые техники");
        List<List<String>> tRows = new ArrayList<>();
        if (m.getTechniques() != null) {
            for (Technique t : m.getTechniques()) {
                tRows.add(List.of(safe(t.getName()), safe(t.getType()),
                        safe(t.getOwner()), Money.format(t.getDamage())));
            }
        }
        techniques.withTable(List.of("Техника", "Тип", "Владелец", "Урон"), tRows);
        out.add(techniques);

        // Необязательные блоки: добавляем секцию, только если данные есть в миссии
        if (m.getEconomicAssessment() != null) {
            EconomicAssessment ea = m.getEconomicAssessment();
            out.add(ReportSection.of("Экономическая оценка")
                    .addRow("Общий ущерб", Money.format(ea.getTotalDamageCost()))
                    .addRow("Инфраструктура", Money.format(ea.getInfrastructureDamage()))
                    .addRow("Коммерческий", Money.format(ea.getCommercialDamage()))
                    .addRow("Транспорт", Money.format(ea.getTransportDamage()))
                    .addRow("Восстановление (дн.)", String.valueOf(ea.getRecoveryEstimateDays()))
                    .addRow("Страховка", ea.isInsuranceCovered() ? "Да" : "Нет"));
        }

        if (m.getCivilianImpact() != null) {
            CivilianImpact ci = m.getCivilianImpact();
            out.add(ReportSection.of("Гражданское население")
                    .addRow("Эвакуировано", String.valueOf(ci.getEvacuated()))
                    .addRow("Пострадавших", String.valueOf(ci.getInjured()))
                    .addRow("Пропавших", String.valueOf(ci.getMissing()))
                    .addRow("Риск раскрытия", ci.getPublicExposureRisk()));
        }

        if (m.getEnemyActivity() != null) {
            EnemyActivity ea = m.getEnemyActivity();
            out.add(ReportSection.of("Активность противника")
                    .addRow("Поведение", ea.getBehaviorType())
                    .addRow("Мобильность", ea.getMobility())
                    .addRow("Риск эскалации", ea.getEscalationRisk())
                    .addRow("Атакующие паттерны", String.join(", ", ea.getAttackPatterns()))
                    .addRow("Цели", String.join(", ", ea.getTargetPriority())));
        }

        if (m.getEnvironmentConditions() != null) {
            EnvironmentConditions ec = m.getEnvironmentConditions();
            out.add(ReportSection.of("Условия среды")
                    .addRow("Погода", ec.getWeather())
                    .addRow("Время суток", ec.getTimeOfDay())
                    .addRow("Видимость", ec.getVisibility())
                    .addRow("Плотность энергии", String.valueOf(ec.getCursedEnergyDensity())));
        }

        if (m.getOperationTimeline() != null && !m.getOperationTimeline().isEmpty()) {
            ReportSection timeline = ReportSection.of("Хронология операции");
            List<List<String>> rows = new ArrayList<>();
            for (OperationTimelineEvent e : m.getOperationTimeline()) {
                rows.add(List.of(safe(e.getTimestamp()), safe(e.getType()), safe(e.getDescription())));
            }
            timeline.withTable(List.of("Время", "Тип", "Описание"), rows);
            out.add(timeline);
        }

        if (m.getNote() != null && !m.getNote().isBlank()) {
            out.add(ReportSection.of("Примечание").addRow("Текст", m.getNote()));
        }

        return out;
    }

    private String safe(String s) { return s == null ? "" : s; }
}
