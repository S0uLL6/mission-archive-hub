package org.jujutsu.archive.parser;

import org.jujutsu.archive.model.*;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Построчный журнал событий. Каждая строка вида TAG|p1|p2|...
 * Поддерживает .log + файлы без расширения, начинающиеся с MISSION_CREATED|.
 */
@Component
public class LogMissionParser implements MissionParser {

    @Override
    public boolean supports(String filename) {
        if (filename == null) return false;
        String n = filename.toLowerCase();
        // .log — точное совпадение; файл без расширения тоже разбираем как лог
        return n.endsWith(".log") || !n.contains(".");
    }

    @Override
    public String formatName() { return "log"; }

    @Override
    public Mission parse(InputStream input) throws Exception {
        Mission m = new Mission();
        List<Sorcerer>  sorcerers  = new ArrayList<>();
        List<Technique> techniques = new ArrayList<>();
        List<OperationTimelineEvent> timeline = new ArrayList<>();
        List<String> attackPatterns = new ArrayList<>();
        String enemyBehavior = null;
        CivilianImpact civ = null;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String raw;
            while ((raw = br.readLine()) != null) {
                String line = raw.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\|");
                String tag = parts[0];

                switch (tag) {
                    case "MISSION_CREATED" -> {
                        if (parts.length > 1) m.setMissionId(parts[1]);
                        if (parts.length > 2) m.setDate(parts[2]);
                        if (parts.length > 3) m.setLocation(parts[3]);
                    }
                    case "CURSE_DETECTED" -> m.setCurse(new Curse(
                            parts.length > 1 ? parts[1] : "",
                            parts.length > 2 ? parts[2] : ""
                    ));
                    case "SORCERER_ASSIGNED" -> sorcerers.add(new Sorcerer(
                            parts.length > 1 ? parts[1] : "",
                            parts.length > 2 ? parts[2] : ""
                    ));
                    case "TECHNIQUE_USED" -> techniques.add(new Technique(
                            parts.length > 1 ? parts[1] : "",
                            parts.length > 2 ? parts[2] : "",
                            parts.length > 3 ? parts[3] : "",
                            parts.length > 4 ? parseLong(parts[4]) : 0
                    ));
                    case "TIMELINE_EVENT" -> {
                        OperationTimelineEvent e = new OperationTimelineEvent();
                        if (parts.length > 1) e.setTimestamp(parts[1]);
                        if (parts.length > 2) e.setType(parts[2]);
                        if (parts.length > 3) e.setDescription(parts[3]);
                        timeline.add(e);
                    }
                    case "ENEMY_ACTION" -> {
                        if (enemyBehavior == null && parts.length > 1) enemyBehavior = parts[1];
                        if (parts.length > 2) attackPatterns.add(parts[2]);
                    }
                    case "CIVILIAN_IMPACT" -> civ = parseCivilian(Arrays.copyOfRange(parts, 1, parts.length));
                    case "MISSION_RESULT" -> {
                        if (parts.length > 1) m.setOutcome(parts[1]);
                        for (int i = 2; i < parts.length; i++) {
                            Map.Entry<String, String> kv = splitKeyValue(parts[i]);
                            if (kv != null && "damageCost".equals(kv.getKey())) {
                                m.setDamageCost(parseLong(kv.getValue()));
                            }
                        }
                    }
                    default -> { /* unknown tag — ignore */ }
                }
            }
        }

        if (enemyBehavior != null || !attackPatterns.isEmpty()) {
            EnemyActivity ea = new EnemyActivity();
            ea.setBehaviorType(enemyBehavior != null ? enemyBehavior : "");
            ea.setAttackPatterns(attackPatterns);
            m.setEnemyActivity(ea);
        }

        m.setSorcerers(sorcerers);
        m.setTechniques(techniques);
        m.setOperationTimeline(timeline);
        m.setCivilianImpact(civ);
        return m;
    }

    private CivilianImpact parseCivilian(String[] kvPairs) {
        CivilianImpact ci = new CivilianImpact();
        for (String p : kvPairs) {
            Map.Entry<String, String> kv = splitKeyValue(p);
            if (kv == null) continue;
            switch (kv.getKey()) {
                case "evacuated" -> ci.setEvacuated(parseInt(kv.getValue()));
                case "injured"   -> ci.setInjured(parseInt(kv.getValue()));
                case "missing"   -> ci.setMissing(parseInt(kv.getValue()));
                default -> { /* ignore */ }
            }
        }
        return ci;
    }

    private Map.Entry<String, String> splitKeyValue(String token) {
        int idx = token.indexOf('=');
        if (idx < 0) return null;
        return new AbstractMap.SimpleEntry<>(
                token.substring(0, idx).trim(),
                token.substring(idx + 1).trim()
        );
    }

    private long parseLong(String s) {
        try { return Long.parseLong(s.trim()); } catch (NumberFormatException e) { return 0; }
    }

    private int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return 0; }
    }
}
