package org.jujutsu.archive.report;

import org.jujutsu.archive.model.Mission;
import org.jujutsu.archive.model.Sorcerer;
import org.jujutsu.archive.model.Technique;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Декоратор, добавляющий к любому отчёту секцию «Расширенная статистика»:
 * число участников, число техник, суммарный/средний урон, распределение по рангам.
 */
public class StatisticsDecorator extends MissionReportDecorator {

    public StatisticsDecorator(MissionReport wrapped) {
        super(wrapped);
    }

    @Override
    public List<ReportSection> build(Mission m) {
        List<ReportSection> base = new ArrayList<>(wrapped.build(m));
        base.add(buildStatsSection(m));
        return base;
    }

    private ReportSection buildStatsSection(Mission m) {
        List<Sorcerer>  sorcerers  = m.getSorcerers()  != null ? m.getSorcerers()  : List.of();
        List<Technique> techniques = m.getTechniques() != null ? m.getTechniques() : List.of();

        long totalDamage = techniques.stream().mapToLong(Technique::getDamage).sum();
        double avgDamage = techniques.isEmpty() ? 0.0 : (double) totalDamage / techniques.size();

        return ReportSection.of("Расширенная статистика")
                .addRow("Участников", String.valueOf(sorcerers.size()))
                .addRow("Техник применено", String.valueOf(techniques.size()))
                .addRow("Суммарный урон", Money.format(totalDamage))
                .addRow("Средний урон", Money.format(Math.round(avgDamage)))
                .addRow("Распределение по рангам", formatRankDistribution(sorcerers));
    }

    private String formatRankDistribution(List<Sorcerer> sorcerers) {
        if (sorcerers.isEmpty()) return "—";
        Map<String, Integer> counts = new TreeMap<>();
        for (Sorcerer s : sorcerers) {
            String rank = (s.getRank() == null || s.getRank().isBlank()) ? "—" : s.getRank();
            counts.merge(rank, 1, Integer::sum);
        }
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            if (!first) sb.append(", ");
            sb.append(e.getKey()).append(": ").append(e.getValue());
            first = false;
        }
        return sb.toString();
    }
}
