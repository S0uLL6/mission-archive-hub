package org.jujutsu.archive.report;

import org.jujutsu.archive.model.*;

import java.util.ArrayList;
import java.util.List;

/** Отчёт по рискам: угроза, ущерб, гражданские, противник. */
public class RiskReport implements MissionReport {

    @Override
    public String getTitle() { return "Отчёт по рискам"; }

    @Override
    public List<ReportSection> build(Mission m) {
        List<ReportSection> out = new ArrayList<>();

        out.add(ReportSection.of("Угроза")
                .addRow("Проклятие", m.getCurse() != null ? m.getCurse().getName() : null)
                .addRow("Уровень угрозы", m.getCurse() != null ? m.getCurse().getThreatLevel() : null)
                .addRow("Исход миссии", m.getOutcome()));

        ReportSection damage = ReportSection.of("Финансовый ущерб")
                .addRow("Общий ущерб", Money.format(m.getDamageCost()));
        if (m.getEconomicAssessment() != null) {
            EconomicAssessment ea = m.getEconomicAssessment();
            damage.addRow("Инфраструктура", Money.format(ea.getInfrastructureDamage()))
                  .addRow("Восстановление", ea.getRecoveryEstimateDays() + " дней")
                  .addRow("Страховка", ea.isInsuranceCovered() ? "Да" : "Нет");
        }
        out.add(damage);

        if (m.getCivilianImpact() != null) {
            CivilianImpact ci = m.getCivilianImpact();
            out.add(ReportSection.of("Гражданские")
                    .addRow("Эвакуировано", String.valueOf(ci.getEvacuated()))
                    .addRow("Пострадавших", String.valueOf(ci.getInjured()))
                    .addRow("Пропавших", String.valueOf(ci.getMissing()))
                    .addRow("Риск раскрытия", ci.getPublicExposureRisk()));
        }

        if (m.getEnemyActivity() != null) {
            EnemyActivity ea = m.getEnemyActivity();
            out.add(ReportSection.of("Риск эскалации")
                    .addRow("Риск эскалации", ea.getEscalationRisk())
                    .addRow("Мобильность", ea.getMobility())
                    .addRow("Поведение", ea.getBehaviorType()));
        }

        return out;
    }
}
