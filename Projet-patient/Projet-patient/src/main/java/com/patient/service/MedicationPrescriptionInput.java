package com.patient.service;

import java.math.BigDecimal;

public class MedicationPrescriptionInput {

    private Integer medicamentId;
    private BigDecimal matin;
    private BigDecimal midi;
    private BigDecimal soir;
    private Integer dureeJours;

    public MedicationPrescriptionInput() {
    }

    public MedicationPrescriptionInput(Integer medicamentId, BigDecimal matin, BigDecimal midi, BigDecimal soir,
            Integer dureeJours) {
        this.medicamentId = medicamentId;
        this.matin = matin;
        this.midi = midi;
        this.soir = soir;
        this.dureeJours = dureeJours;
    }

    public Integer medicamentId() {
        return medicamentId;
    }

    public BigDecimal matin() {
        return matin;
    }

    public BigDecimal midi() {
        return midi;
    }

    public BigDecimal soir() {
        return soir;
    }

    public Integer dureeJours() {
        return dureeJours;
    }
}
