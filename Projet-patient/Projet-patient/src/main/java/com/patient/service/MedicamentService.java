package com.patient.service;

import com.patient.entity.Medicament;
import com.patient.repository.MedicamentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MedicamentService {

    private final MedicamentRepository medicamentRepository;

    public MedicamentService(MedicamentRepository medicamentRepository) {
        this.medicamentRepository = medicamentRepository;
    }

    @Transactional(readOnly = true)
    public List<Medicament> findAll() {
        return medicamentRepository.findAllByOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public Medicament findById(Integer id) {
        if (id == null || id < 1) {
            throw new IllegalArgumentException("L'identifiant du médicament doit être positif.");
        }
        return medicamentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Médicament introuvable : " + id));
    }

    public Medicament create(String nom) {
        if (nom == null || nom.isBlank() || nom.trim().length() > 120) {
            throw new IllegalArgumentException("Le nom du médicament est obligatoire (120 caractères maximum).");
        }
        String normalizedName = nom.trim();
        return medicamentRepository.findByNomIgnoreCase(normalizedName)
                .orElseGet(() -> {
                    Medicament medicament = new Medicament();
                    medicament.setNom(normalizedName);
                    return medicamentRepository.save(medicament);
                });
    }
}
