package org.jujutsu.archive.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

// Одно событие в хронологии операции: метка времени, тип, описание.
@Entity
@Table(name = "operation_timeline_events")
public class OperationTimelineEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String timestamp;
    private String type;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Обратная ссылка на миссию (@JsonIgnore — против рекурсии в JSON).
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mission_id")
    @JsonIgnore
    private Mission mission;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String v) { this.timestamp = v; }

    public String getType() { return type; }
    public void setType(String v) { this.type = v; }

    public String getDescription() { return description; }
    public void setDescription(String v) { this.description = v; }

    public Mission getMission() { return mission; }
    public void setMission(Mission v) { this.mission = v; }
}
