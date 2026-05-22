package org.jujutsu.archive.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Корневая сущность архива — миссия колледжа.
 * Связи: Curse 1:1, Sorcerer 1:N, Technique 1:N, остальные блоки — 1:1 (опциональны).
 * Списки строк (теги, отряды и т.д.) — @ElementCollection в отдельных таблицах.
 */
@Entity
@Table(name = "missions")
public class Mission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "mission_id", unique = true, nullable = false)
    private String missionId;

    private String date;
    private String location;
    private String outcome;
    private long damageCost;
    private String missionAge;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "source_format")
    private String sourceFormat;

    // ---- Связанные сущности ----
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "curse_id")
    private Curse curse;

    @OneToMany(mappedBy = "mission", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Sorcerer> sorcerers = new ArrayList<>();

    @OneToMany(mappedBy = "mission", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Technique> techniques = new ArrayList<>();

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "economic_assessment_id")
    private EconomicAssessment economicAssessment;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "civilian_impact_id")
    private CivilianImpact civilianImpact;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "enemy_activity_id")
    private EnemyActivity enemyActivity;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "environment_conditions_id")
    private EnvironmentConditions environmentConditions;

    @OneToMany(mappedBy = "mission", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OperationTimelineEvent> operationTimeline = new ArrayList<>();

    // ---- Списки тегов (хранятся в отдельных JOIN-таблицах) ----
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "mission_operation_tags", joinColumns = @JoinColumn(name = "mission_id"))
    @Column(name = "tag")
    private List<String> operationTags = new ArrayList<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "mission_support_units", joinColumns = @JoinColumn(name = "mission_id"))
    @Column(name = "unit")
    private List<String> supportUnits = new ArrayList<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "mission_recommendations", joinColumns = @JoinColumn(name = "mission_id"))
    @Column(name = "recommendation", columnDefinition = "TEXT")
    private List<String> recommendations = new ArrayList<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "mission_artifacts", joinColumns = @JoinColumn(name = "mission_id"))
    @Column(name = "artifact")
    private List<String> artifactsRecovered = new ArrayList<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "mission_evacuation_zones", joinColumns = @JoinColumn(name = "mission_id"))
    @Column(name = "zone")
    private List<String> evacuationZones = new ArrayList<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "mission_status_effects", joinColumns = @JoinColumn(name = "mission_id"))
    @Column(name = "effect")
    private List<String> statusEffects = new ArrayList<>();

    public Mission() {}

    @PrePersist
    public void onCreate() {
        if (createdAt == null) createdAt = Instant.now();
    }

    // Геттеры / сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMissionId() { return missionId; }
    public void setMissionId(String missionId) { this.missionId = missionId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getOutcome() { return outcome; }
    public void setOutcome(String outcome) { this.outcome = outcome; }

    public long getDamageCost() { return damageCost; }
    public void setDamageCost(long damageCost) { this.damageCost = damageCost; }

    public String getMissionAge() { return missionAge; }
    public void setMissionAge(String missionAge) { this.missionAge = missionAge; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public String getSourceFormat() { return sourceFormat; }
    public void setSourceFormat(String sourceFormat) { this.sourceFormat = sourceFormat; }

    public Curse getCurse() { return curse; }
    public void setCurse(Curse curse) { this.curse = curse; }

    public List<Sorcerer> getSorcerers() { return sorcerers; }
    public void setSorcerers(List<Sorcerer> sorcerers) {
        this.sorcerers.clear();
        if (sorcerers != null) sorcerers.forEach(this::addSorcerer);
    }
    public void addSorcerer(Sorcerer s) {
        sorcerers.add(s);
        s.setMission(this);
    }

    public List<Technique> getTechniques() { return techniques; }
    public void setTechniques(List<Technique> techniques) {
        this.techniques.clear();
        if (techniques != null) techniques.forEach(this::addTechnique);
    }
    public void addTechnique(Technique t) {
        techniques.add(t);
        t.setMission(this);
    }

    public EconomicAssessment getEconomicAssessment() { return economicAssessment; }
    public void setEconomicAssessment(EconomicAssessment v) { this.economicAssessment = v; }

    public CivilianImpact getCivilianImpact() { return civilianImpact; }
    public void setCivilianImpact(CivilianImpact v) { this.civilianImpact = v; }

    public EnemyActivity getEnemyActivity() { return enemyActivity; }
    public void setEnemyActivity(EnemyActivity v) { this.enemyActivity = v; }

    public EnvironmentConditions getEnvironmentConditions() { return environmentConditions; }
    public void setEnvironmentConditions(EnvironmentConditions v) { this.environmentConditions = v; }

    public List<OperationTimelineEvent> getOperationTimeline() { return operationTimeline; }
    public void setOperationTimeline(List<OperationTimelineEvent> v) {
        this.operationTimeline.clear();
        if (v != null) v.forEach(this::addTimelineEvent);
    }
    public void addTimelineEvent(OperationTimelineEvent e) {
        operationTimeline.add(e);
        e.setMission(this);
    }

    public List<String> getOperationTags() { return operationTags; }
    public void setOperationTags(List<String> v) { this.operationTags = v != null ? v : new ArrayList<>(); }

    public List<String> getSupportUnits() { return supportUnits; }
    public void setSupportUnits(List<String> v) { this.supportUnits = v != null ? v : new ArrayList<>(); }

    public List<String> getRecommendations() { return recommendations; }
    public void setRecommendations(List<String> v) { this.recommendations = v != null ? v : new ArrayList<>(); }

    public List<String> getArtifactsRecovered() { return artifactsRecovered; }
    public void setArtifactsRecovered(List<String> v) { this.artifactsRecovered = v != null ? v : new ArrayList<>(); }

    public List<String> getEvacuationZones() { return evacuationZones; }
    public void setEvacuationZones(List<String> v) { this.evacuationZones = v != null ? v : new ArrayList<>(); }

    public List<String> getStatusEffects() { return statusEffects; }
    public void setStatusEffects(List<String> v) { this.statusEffects = v != null ? v : new ArrayList<>(); }
}
