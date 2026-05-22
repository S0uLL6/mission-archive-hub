package org.jujutsu.archive.parser;

import org.jujutsu.archive.model.*;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * INI-подобный формат: секции [SECTION] и пары key=value.
 * SORCERER и TECHNIQUE могут повторяться — собираются в списки.
 */
@Component
public class TxtMissionParser implements MissionParser {

    @Override
    public boolean supports(String filename) {
        return filename != null && filename.toLowerCase().endsWith(".txt");
    }

    @Override
    public String formatName() { return "txt"; }

    @Override
    public Mission parse(InputStream input) throws Exception {
        ParsedSections ps = readSections(input);
        Map<String, String> main = ps.sections.getOrDefault("MISSION", Map.of());

        Mission m = new Mission();
        m.setMissionId(main.getOrDefault("missionId", ""));
        m.setDate(main.getOrDefault("date", ""));
        m.setLocation(main.getOrDefault("location", ""));
        m.setOutcome(main.getOrDefault("outcome", ""));
        m.setDamageCost(parseLong(main.getOrDefault("damageCost", "0")));
        m.setNote(main.get("note"));

        m.setCurse(parseCurse(ps.sections.getOrDefault("CURSE", Map.of())));
        m.setSorcerers(parseSorcerers(ps.sorcerers));
        m.setTechniques(parseTechniques(ps.techniques));
        m.setEnvironmentConditions(parseEnvironment(ps.sections.getOrDefault("ENVIRONMENT", Map.of())));
        return m;
    }

    private ParsedSections readSections(InputStream input) throws Exception {
        ParsedSections ps = new ParsedSections();
        Map<String, String> current = null;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                String l = line.trim();
                if (l.isEmpty()) continue;
                if (l.startsWith("[") && l.endsWith("]")) {
                    String name = l.substring(1, l.length() - 1).toUpperCase();
                    current = new LinkedHashMap<>();
                    if ("SORCERER".equals(name)) ps.sorcerers.add(current);
                    else if ("TECHNIQUE".equals(name)) ps.techniques.add(current);
                    else ps.sections.put(name, current);
                } else if (current != null) {
                    int idx = l.indexOf('=');
                    if (idx > 0) current.put(l.substring(0, idx).trim(), l.substring(idx + 1).trim());
                }
            }
        }
        return ps;
    }

    private Curse parseCurse(Map<String, String> s) {
        if (s.isEmpty()) return null;
        return new Curse(s.getOrDefault("name", ""), s.getOrDefault("threatLevel", ""));
    }

    private List<Sorcerer> parseSorcerers(List<Map<String, String>> sections) {
        List<Sorcerer> list = new ArrayList<>();
        for (Map<String, String> s : sections) {
            list.add(new Sorcerer(s.getOrDefault("name", ""), s.getOrDefault("rank", "")));
        }
        return list;
    }

    private List<Technique> parseTechniques(List<Map<String, String>> sections) {
        List<Technique> list = new ArrayList<>();
        for (Map<String, String> t : sections) {
            list.add(new Technique(
                    t.getOrDefault("name", ""),
                    t.getOrDefault("type", ""),
                    t.getOrDefault("owner", ""),
                    parseLong(t.getOrDefault("damage", "0"))
            ));
        }
        return list;
    }

    private EnvironmentConditions parseEnvironment(Map<String, String> s) {
        if (s.isEmpty()) return null;
        EnvironmentConditions ec = new EnvironmentConditions();
        ec.setWeather(s.getOrDefault("weather", ""));
        ec.setTimeOfDay(s.getOrDefault("timeOfDay", ""));
        ec.setVisibility(s.getOrDefault("visibility", ""));
        ec.setCursedEnergyDensity(parseDouble(s.getOrDefault("cursedEnergyDensity", "0")));
        return ec;
    }

    private long parseLong(String s) {
        try { return Long.parseLong(s); } catch (NumberFormatException e) { return 0; }
    }

    private double parseDouble(String s) {
        try { return Double.parseDouble(s); } catch (NumberFormatException e) { return 0.0; }
    }

    private static class ParsedSections {
        final Map<String, Map<String, String>> sections  = new LinkedHashMap<>();
        final List<Map<String, String>>        sorcerers = new ArrayList<>();
        final List<Map<String, String>>        techniques = new ArrayList<>();
    }
}
