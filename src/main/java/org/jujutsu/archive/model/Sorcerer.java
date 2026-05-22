package org.jujutsu.archive.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

// Маг — участник операции. Принадлежит одной миссии.
@Entity
@Table(name = "sorcerers")
public class Sorcerer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String rank;

    // Обратная ссылка на миссию. @JsonIgnore — чтобы не было
    // бесконечной рекурсии при сериализации миссии в JSON.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mission_id")
    @JsonIgnore
    private Mission mission;

    public Sorcerer() {}

    public Sorcerer(String name, String rank) {
        this.name = name;
        this.rank = rank;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRank() { return rank; }
    public void setRank(String rank) { this.rank = rank; }

    public Mission getMission() { return mission; }
    public void setMission(Mission mission) { this.mission = mission; }
}
