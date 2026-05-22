package org.jujutsu.archive.report;

import org.jujutsu.archive.model.Mission;

import java.util.ArrayList;
import java.util.List;

/** Краткое резюме: общая информация + проклятие. */
public class SummaryReport implements MissionReport {

    @Override
    public String getTitle() { return "Краткое резюме"; }

    @Override
    public List<ReportSection> build(Mission m) {
        List<ReportSection> out = new ArrayList<>();
        out.add(ReportSection.of("Общая информация")
                .addRow("ID миссии", m.getMissionId())
                .addRow("Дата", m.getDate())
                .addRow("Локация", m.getLocation())
                .addRow("Исход", m.getOutcome())
                .addRow("Ущерб", Money.format(m.getDamageCost())));

        out.add(ReportSection.of("Проклятие")
                .addRow("Название", m.getCurse() != null ? m.getCurse().getName() : null)
                .addRow("Уровень угрозы", m.getCurse() != null ? m.getCurse().getThreatLevel() : null));

        return out;
    }
}
