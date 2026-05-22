package org.jujutsu.archive.parser;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jujutsu.archive.model.*;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Базовый парсер для форматов, которые Jackson читает в дерево JsonNode
 * (JSON и YAML). Вся логика обхода дерева общая — подклассы лишь
 * поставляют свой ObjectMapper и описывают поддерживаемое расширение.
 */
public abstract class JacksonMissionParser implements MissionParser {

    /** ObjectMapper конкретного формата (обычный для JSON, с YAMLFactory для YAML). */
    protected abstract ObjectMapper mapper();

    @Override
    public Mission parse(InputStream input) throws Exception {
        JsonNode root = mapper().readTree(input);

        Mission m = new Mission();
        m.setMissionId(root.path("missionId").asText(""));
        m.setDate(root.path("date").asText(""));
        m.setLocation(root.path("location").asText(""));
        m.setOutcome(root.path("outcome").asText(""));
        m.setDamageCost(root.path("damageCost").asLong(0));
        m.setMissionAge(root.path("missionAge").asText(""));
        m.setNote(parseNote(root));

        m.setCurse(parseCurse(root.path("curse")));
        m.setSorcerers(parseSorcerers(root.path("sorcerers")));
        m.setTechniques(parseTechniques(root.path("techniques")));

        m.setEconomicAssessment(parseEconomicAssessment(root.path("economicAssessment")));
        m.setCivilianImpact(parseCivilianImpact(root.path("civilianImpact")));
        m.setEnemyActivity(parseEnemyActivity(root.path("enemyActivity")));
        m.setEnvironmentConditions(parseEnvironmentConditions(root.path("environmentConditions")));
        m.setOperationTimeline(parseTimeline(root.path("operationTimeline")));

        m.setOperationTags(parseStringList(root.path("operationTags")));
        m.setSupportUnits(parseStringList(root.path("supportUnits")));
        m.setRecommendations(parseStringList(root.path("recommendations")));
        m.setArtifactsRecovered(parseStringList(root.path("artifactsRecovered")));
        m.setEvacuationZones(parseStringList(root.path("evacuationZones")));
        m.setStatusEffects(parseStringList(root.path("statusEffects")));

        return m;
    }

    private String parseNote(JsonNode root) {
        String n = root.path("note").asText(null);
        return (n == null || n.isBlank()) ? null : n;
    }

    private Curse parseCurse(JsonNode node) {
        if (node.isMissingNode() || node.isNull()) return null;
        return new Curse(node.path("name").asText(""), node.path("threatLevel").asText(""));
    }

    private List<Sorcerer> parseSorcerers(JsonNode node) {
        List<Sorcerer> list = new ArrayList<>();
        for (JsonNode n : node) {
            list.add(new Sorcerer(n.path("name").asText(""), n.path("rank").asText("")));
        }
        return list;
    }

    private List<Technique> parseTechniques(JsonNode node) {
        List<Technique> list = new ArrayList<>();
        for (JsonNode n : node) {
            list.add(new Technique(
                    n.path("name").asText(""),
                    n.path("type").asText(""),
                    n.path("owner").asText(""),
                    n.path("damage").asLong(0)
            ));
        }
        return list;
    }

    private EconomicAssessment parseEconomicAssessment(JsonNode node) {
        if (node.isMissingNode() || node.isNull()) return null;
        EconomicAssessment ea = new EconomicAssessment();
        ea.setTotalDamageCost(node.path("totalDamageCost").asLong(0));
        ea.setInfrastructureDamage(node.path("infrastructureDamage").asLong(0));
        ea.setCommercialDamage(node.path("commercialDamage").asLong(0));
        ea.setTransportDamage(node.path("transportDamage").asLong(0));
        ea.setRecoveryEstimateDays(node.path("recoveryEstimateDays").asInt(0));
        ea.setInsuranceCovered(node.path("insuranceCovered").asBoolean(false));
        return ea;
    }

    private CivilianImpact parseCivilianImpact(JsonNode node) {
        if (node.isMissingNode() || node.isNull()) return null;
        CivilianImpact ci = new CivilianImpact();
        ci.setEvacuated(node.path("evacuated").asInt(0));
        ci.setInjured(node.path("injured").asInt(0));
        ci.setMissing(node.path("missing").asInt(0));
        ci.setPublicExposureRisk(node.path("publicExposureRisk").asText(""));
        return ci;
    }

    private EnemyActivity parseEnemyActivity(JsonNode node) {
        if (node.isMissingNode() || node.isNull()) return null;
        EnemyActivity ea = new EnemyActivity();
        ea.setBehaviorType(node.path("behaviorType").asText(""));
        ea.setMobility(node.path("mobility").asText(""));
        ea.setEscalationRisk(node.path("escalationRisk").asText(""));
        ea.setTargetPriority(parseStringList(node.path("targetPriority")));
        ea.setAttackPatterns(parseStringList(node.path("attackPatterns")));
        return ea;
    }

    private EnvironmentConditions parseEnvironmentConditions(JsonNode node) {
        if (node.isMissingNode() || node.isNull()) return null;
        EnvironmentConditions ec = new EnvironmentConditions();
        ec.setWeather(node.path("weather").asText(""));
        ec.setTimeOfDay(node.path("timeOfDay").asText(""));
        ec.setVisibility(node.path("visibility").asText(""));
        ec.setCursedEnergyDensity(node.path("cursedEnergyDensity").asDouble(0));
        return ec;
    }

    private List<OperationTimelineEvent> parseTimeline(JsonNode node) {
        List<OperationTimelineEvent> list = new ArrayList<>();
        for (JsonNode n : node) {
            OperationTimelineEvent e = new OperationTimelineEvent();
            e.setTimestamp(n.path("timestamp").asText(""));
            e.setType(n.path("type").asText(""));
            e.setDescription(n.path("description").asText(""));
            list.add(e);
        }
        return list;
    }

    private List<String> parseStringList(JsonNode node) {
        List<String> list = new ArrayList<>();
        for (JsonNode n : node) list.add(n.asText(""));
        return list;
    }
}
