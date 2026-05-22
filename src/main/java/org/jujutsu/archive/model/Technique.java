package org.jujutsu.archive.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

// Применённая в миссии техника: название, тип, владелец, урон.
@Entity
@Table(name = "techniques")
public class Technique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String type;
    private String owner;
    private long damage;

    // Обратная ссылка на миссию (@JsonIgnore — против рекурсии в JSON).
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mission_id")
    @JsonIgnore
    private Mission mission;

    public Technique() {}

    public Technique(String name, String type, String owner, long damage) {
        this.name = name;
        this.type = type;
        this.owner = owner;
        this.damage = damage;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }

    public long getDamage() { return damage; }
    public void setDamage(long damage) { this.damage = damage; }

    public Mission getMission() { return mission; }
    public void setMission(Mission mission) { this.mission = mission; }
}
