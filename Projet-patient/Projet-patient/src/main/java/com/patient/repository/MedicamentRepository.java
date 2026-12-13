package com.patient.repository;

import com.patient.entity.Medicament;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MedicamentRepository extends JpaRepository<Medicament, Integer> {

    Optional<Medicament> findByNomIgnoreCase(String nom);

    List<Medicament> findAllByOrderByIdAsc();
}
