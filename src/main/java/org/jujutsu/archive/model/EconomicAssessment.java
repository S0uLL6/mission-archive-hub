package org.jujutsu.archive.model;

import jakarta.persistence.*;

// Необязательный блок миссии — детальная экономическая оценка ущерба.
@Entity
@Table(name = "economic_assessments")
public class EconomicAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long totalDamageCost;
    private long infrastructureDamage;
    private long commercialDamage;
    private long transportDamage;
    private int recoveryEstimateDays;
    private boolean insuranceCovered;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public long getTotalDamageCost() { return totalDamageCost; }
    public void setTotalDamageCost(long v) { this.totalDamageCost = v; }

    public long getInfrastructureDamage() { return infrastructureDamage; }
    public void setInfrastructureDamage(long v) { this.infrastructureDamage = v; }

    public long getCommercialDamage() { return commercialDamage; }
    public void setCommercialDamage(long v) { this.commercialDamage = v; }

    public long getTransportDamage() { return transportDamage; }
    public void setTransportDamage(long v) { this.transportDamage = v; }

    public int getRecoveryEstimateDays() { return recoveryEstimateDays; }
    public void setRecoveryEstimateDays(int v) { this.recoveryEstimateDays = v; }

    public boolean isInsuranceCovered() { return insuranceCovered; }
    public void setInsuranceCovered(boolean v) { this.insuranceCovered = v; }
}
