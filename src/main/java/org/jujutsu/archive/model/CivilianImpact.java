package org.jujutsu.archive.model;

import jakarta.persistence.*;

// Необязательный блок миссии — воздействие на гражданское население.
@Entity
@Table(name = "civilian_impacts")
public class CivilianImpact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int evacuated;
    private int injured;
    private int missing;
    private String publicExposureRisk;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getEvacuated() { return evacuated; }
    public void setEvacuated(int v) { this.evacuated = v; }

    public int getInjured() { return injured; }
    public void setInjured(int v) { this.injured = v; }

    public int getMissing() { return missing; }
    public void setMissing(int v) { this.missing = v; }

    public String getPublicExposureRisk() { return publicExposureRisk; }
    public void setPublicExposureRisk(String v) { this.publicExposureRisk = v; }
}
