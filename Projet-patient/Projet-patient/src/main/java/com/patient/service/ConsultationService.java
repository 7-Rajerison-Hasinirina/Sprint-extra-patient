package com.patient.service;

import com.patient.entity.Consultation;
import com.patient.entity.MedecinPatient;
import com.patient.entity.Medicament;
import com.patient.entity.Ordonnance;
import com.patient.entity.OrdonnanceMedicament;
import com.patient.entity.Role;
import com.patient.entity.User;
import com.patient.repository.ConsultationRepository;
import com.patient.repository.MedecinPatientRepository;
import com.patient.repository.MedicamentRepository;
import com.patient.repository.OrdonnanceRepository;
import com.patient.repository.RoleRepository;
import com.patient.repository.UserRepository;
import com.patient.repository.UserRoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class ConsultationService {

    private static final String ROLE_PATIENT = "patient";
    private static final String ROLE_MEDECIN = "medecin";

    private final ConsultationRepository consultationRepository;
    private final MedecinPatientRepository medecinPatientRepository;
    private final MedicamentRepository medicamentRepository;
    private final OrdonnanceRepository ordonnanceRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;

    public ConsultationService(
            ConsultationRepository consultationRepository,
            MedecinPatientRepository medecinPatientRepository,
            MedicamentRepository medicamentRepository,
            OrdonnanceRepository ordonnanceRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository) {
        this.consultationRepository = consultationRepository;
        this.medecinPatientRepository = medecinPatientRepository;
        this.medicamentRepository = medicamentRepository;
        this.ordonnanceRepository = ordonnanceRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
    }

    public Consultation create(
            Integer medecinId,
            Integer patientId,
            String tension,
            BigDecimal poids,
            BigDecimal temperature,
            Integer bpm,
            List<MedicationPrescriptionInput> prescriptions) {
        User medecin = findUserWithRole(medecinId, ROLE_MEDECIN, "Le médecin est introuvable.");
        User patient = findUserWithRole(patientId, ROLE_PATIENT, "Le patient est introuvable.");
        validateMeasurements(tension, poids, temperature, bpm);

        if (prescriptions == null || prescriptions.isEmpty()) {
            throw new IllegalArgumentException("Ajoutez au moins un médicament à l'ordonnance.");
        }
        Set<Integer> medicationIds = new HashSet<>();
        for (MedicationPrescriptionInput prescription : prescriptions) {
            validatePrescription(prescription);
            if (!medicationIds.add(prescription.medicamentId())) {
                throw new IllegalArgumentException("Un même médicament ne peut apparaître qu'une fois par ordonnance.");
            }
        }

        Consultation consultation = new Consultation();
        consultation.setMedecin(medecin);
        consultation.setPatient(patient);
        consultation.setTension(tension.trim());
        consultation.setPoids(poids);
        consultation.setTemperature(temperature);
        consultation.setBpm(bpm);
        Consultation savedConsultation = consultationRepository.save(consultation);

        if (!medecinPatientRepository.existsByMedecinIdAndPatientId(medecinId, patientId)) {
            MedecinPatient relation = new MedecinPatient();
            relation.setMedecin(medecin);
            relation.setPatient(patient);
            medecinPatientRepository.save(relation);
        }

        Ordonnance ordonnance = new Ordonnance();
        ordonnance.setConsultation(savedConsultation);
        for (MedicationPrescriptionInput prescription : prescriptions) {
            ordonnance.addLigne(createPrescriptionLine(prescription));
        }
        savedConsultation.setOrdonnance(ordonnance);
        ordonnanceRepository.save(ordonnance);
        return savedConsultation;
    }

    @Transactional(readOnly = true)
    public List<Consultation> findHistoryByPatient(Integer patientId) {
        return consultationRepository.findByPatientIdOrderByDateConsultationDesc(patientId);
    }

    @Transactional(readOnly = true)
    public List<MedecinPatient> findDoctorsByPatient(Integer patientId) {
        return medecinPatientRepository.findByPatientIdOrderByDateAssociationDesc(patientId);
    }

    private User findUserWithRole(Integer userId, String roleName, String errorMessage) {
        if (userId == null) {
            throw new IllegalArgumentException(errorMessage);
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(errorMessage));
        Role role = roleRepository.findByLibelle(roleName)
                .orElseThrow(() -> new IllegalStateException("Le rôle " + roleName + " n'existe pas."));
        if (!userRoleRepository.existsByUserAndRole(user, role)) {
            throw new IllegalArgumentException(errorMessage);
        }
        return user;
    }

    private void validateMeasurements(String tension, BigDecimal poids, BigDecimal temperature, Integer bpm) {
        if (tension == null || tension.isBlank() || tension.trim().length() > 30) {
            throw new IllegalArgumentException("La tension est obligatoire (30 caractères maximum).");
        }
        if (poids == null || poids.signum() <= 0 || poids.compareTo(new BigDecimal("999.99")) > 0
                || poids.scale() > 2) {
            throw new IllegalArgumentException("Le poids doit être positif (maximum 999,99 kg).");
        }
        if (temperature == null || temperature.signum() <= 0
                || temperature.compareTo(new BigDecimal("999.9")) > 0 || temperature.scale() > 1) {
            throw new IllegalArgumentException("La température doit être positive (maximum 999,9 °C).");
        }
        if (bpm == null || bpm <= 0 || bpm > 65535) {
            throw new IllegalArgumentException("Le BPM doit être un nombre positif.");
        }
    }

    private OrdonnanceMedicament createPrescriptionLine(MedicationPrescriptionInput input) {
        Medicament medicament = medicamentRepository.findById(input.medicamentId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Médicament introuvable : " + input.medicamentId()));

        OrdonnanceMedicament ligne = new OrdonnanceMedicament();
        ligne.setMedicament(medicament);
        ligne.setMatin(input.matin());
        ligne.setMidi(input.midi());
        ligne.setSoir(input.soir());
        ligne.setDureeJours(input.dureeJours());
        return ligne;
    }

    private void validatePrescription(MedicationPrescriptionInput input) {
        if (input == null || input.medicamentId() == null || input.medicamentId() < 1) {
            throw new IllegalArgumentException("Sélectionnez un médicament valide dans le catalogue.");
        }
        if (!medicamentRepository.existsById(input.medicamentId())) {
            throw new IllegalArgumentException("Médicament introuvable : " + input.medicamentId());
        }

        BigDecimal matin = input.matin();
        BigDecimal midi = input.midi();
        BigDecimal soir = input.soir();
        if (!validDose(matin) || !validDose(midi) || !validDose(soir)
                || (matin.signum() == 0 && midi.signum() == 0 && soir.signum() == 0)) {
            throw new IllegalArgumentException(
                    "Chaque médicament doit avoir une dose positive au moins une fois par jour.");
        }
        if (input.dureeJours() == null || input.dureeJours() < 1 || input.dureeJours() > 365) {
            throw new IllegalArgumentException("La durée du traitement doit être comprise entre 1 et 365 jours.");
        }
    }

    private boolean validDose(BigDecimal dose) {
        return dose != null && dose.signum() >= 0 && dose.compareTo(new BigDecimal("999.99")) <= 0
                && dose.stripTrailingZeros().scale() <= 0;
    }
}
