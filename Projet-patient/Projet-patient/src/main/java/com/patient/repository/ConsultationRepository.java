package com.patient.repository;

import com.patient.entity.Consultation;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConsultationRepository extends JpaRepository<Consultation, Integer> {

    @EntityGraph(attributePaths = {
            "medecin",
            "ordonnance",
            "ordonnance.lignes",
            "ordonnance.lignes.medicament"
    })
    List<Consultation> findByPatientIdOrderByDateConsultationDesc(Integer patientId);
}
