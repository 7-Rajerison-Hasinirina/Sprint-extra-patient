package com.patient.repository;

import com.patient.entity.MedecinPatient;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedecinPatientRepository extends JpaRepository<MedecinPatient, Integer> {

    @EntityGraph(attributePaths = "medecin")
    List<MedecinPatient> findByPatientIdOrderByDateAssociationDesc(Integer patientId);

    boolean existsByMedecinIdAndPatientId(Integer medecinId, Integer patientId);
}
