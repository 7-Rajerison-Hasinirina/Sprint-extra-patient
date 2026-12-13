package com.patient.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "ordonnance_medicament")
public class OrdonnanceMedicament {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ordonnance", nullable = false)
    private Ordonnance ordonnance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_medicament", nullable = false)
    private Medicament medicament;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal matin = BigDecimal.ZERO;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal midi = BigDecimal.ZERO;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal soir = BigDecimal.ZERO;

    @Column(name = "duree_jours", nullable = false)
    private Integer dureeJours;

    public Integer getId() {
        return id;
    }

    public Ordonnance getOrdonnance() {
        return ordonnance;
    }

    public void setOrdonnance(Ordonnance ordonnance) {
        this.ordonnance = ordonnance;
    }

    public Medicament getMedicament() {
        return medicament;
    }

    public void setMedicament(Medicament medicament) {
        this.medicament = medicament;
    }

    public BigDecimal getMatin() {
        return matin;
    }

    public void setMatin(BigDecimal matin) {
        this.matin = matin;
    }

    public BigDecimal getMidi() {
        return midi;
    }

    public void setMidi(BigDecimal midi) {
        this.midi = midi;
    }

    public BigDecimal getSoir() {
        return soir;
    }

    public void setSoir(BigDecimal soir) {
        this.soir = soir;
    }

    public Integer getDureeJours() {
        return dureeJours;
    }

    public void setDureeJours(Integer dureeJours) {
        this.dureeJours = dureeJours;
    }
}
