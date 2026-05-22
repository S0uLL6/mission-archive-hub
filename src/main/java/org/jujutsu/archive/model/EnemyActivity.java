package org.jujutsu.archive.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

// Необязательный блок миссии — активность противника.
@Entity
@Table(name = "enemy_activities")
public class EnemyActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String behaviorType;
    private String mobility;
    private String escalationRisk;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "enemy_target_priority", joinColumns = @JoinColumn(name = "enemy_activity_id"))
    @Column(name = "target")
    private List<String> targetPriority = new ArrayList<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "enemy_attack_patterns", joinColumns = @JoinColumn(name = "enemy_activity_id"))
    @Column(name = "pattern")
    private List<String> attackPatterns = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBehaviorType() { return behaviorType; }
    public void setBehaviorType(String v) { this.behaviorType = v; }

    public List<String> getTargetPriority() { return targetPriority; }
    public void setTargetPriority(List<String> v) { this.targetPriority = v != null ? v : new ArrayList<>(); }

    public List<String> getAttackPatterns() { return attackPatterns; }
    public void setAttackPatterns(List<String> v) { this.attackPatterns = v != null ? v : new ArrayList<>(); }

    public String getMobility() { return mobility; }
    public void setMobility(String v) { this.mobility = v; }

    public String getEscalationRisk() { return escalationRisk; }
    public void setEscalationRisk(String v) { this.escalationRisk = v; }
}
