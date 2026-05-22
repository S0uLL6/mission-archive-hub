package org.jujutsu.archive.model;

import jakarta.persistence.*;

// Необязательный блок миссии — условия среды на месте операции.
@Entity
@Table(name = "environment_conditions")
public class EnvironmentConditions {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String weather;
    private String timeOfDay;
    private String visibility;
    private double cursedEnergyDensity;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getWeather() { return weather; }
    public void setWeather(String v) { this.weather = v; }

    public String getTimeOfDay() { return timeOfDay; }
    public void setTimeOfDay(String v) { this.timeOfDay = v; }

    public String getVisibility() { return visibility; }
    public void setVisibility(String v) { this.visibility = v; }

    public double getCursedEnergyDensity() { return cursedEnergyDensity; }
    public void setCursedEnergyDensity(double v) { this.cursedEnergyDensity = v; }
}
