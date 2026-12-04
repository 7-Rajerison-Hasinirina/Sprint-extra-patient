package com.patient.service;

import com.patient.entity.Role;
import com.patient.entity.User;
import com.patient.entity.UserRole;
import com.patient.repository.RoleRepository;
import com.patient.repository.UserRepository;
import com.patient.repository.UserRoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PatientService {

    private static final String PATIENT_ROLE = "patient";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;

    public PatientService(UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findByRoleLibelle(PATIENT_ROLE);
    }

    @Transactional(readOnly = true)
    public Optional<User> findById(Integer id) {
        Optional<User> user = userRepository.findById(id);
        if (user.isPresent() && isPatient(user.get())) {
            return user;
        }
        return Optional.empty();
    }

    public User create(User patient) {
        if (patient.getMdp() == null || patient.getMdp().isBlank() || patient.getMdp().length() > 50) {
            throw new IllegalArgumentException("Le mot de passe doit contenir entre 1 et 50 caractères.");
        }
        if (userRepository.existsByCin(patient.getCin())) {
            throw new IllegalArgumentException("Ce CIN existe déjà.");
        }
        if (userRepository.existsByTelephone(patient.getTelephone())) {
            throw new IllegalArgumentException("Ce téléphone existe déjà.");
        }

        Role patientRole = roleRepository.findByLibelle(PATIENT_ROLE)
                .orElseThrow(() -> new IllegalStateException("Le rôle patient n'existe pas."));

        patient.setId(null);
        User savedPatient = userRepository.save(patient);

        UserRole userRole = new UserRole();
        userRole.setUser(savedPatient);
        userRole.setRole(patientRole);
        userRoleRepository.save(userRole);

        return savedPatient;
    }

    public User update(Integer id, User patient) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Patient introuvable : " + id));

        if (!isPatient(existing)) {
            throw new IllegalArgumentException("L'utilisateur demandé n'est pas un patient.");
        }

        Optional<User> userWithCin = userRepository.findByCin(patient.getCin());
        if (userWithCin.isPresent() && !userWithCin.get().getId().equals(id)) {
            throw new IllegalArgumentException("Ce CIN existe déjà.");
        }

        Optional<User> userWithTelephone = userRepository.findByTelephone(patient.getTelephone());
        if (userWithTelephone.isPresent() && !userWithTelephone.get().getId().equals(id)) {
            throw new IllegalArgumentException("Ce téléphone existe déjà.");
        }

        existing.setNom(patient.getNom());
        existing.setDateNaissance(patient.getDateNaissance());
        existing.setAdresse(patient.getAdresse());
        existing.setCin(patient.getCin());
        existing.setTelephone(patient.getTelephone());
        return userRepository.save(existing);
    }

    public void deleteById(Integer id) {
        User patient = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Patient introuvable : " + id));

        if (!isPatient(patient)) {
            throw new IllegalArgumentException("L'utilisateur demandé n'est pas un patient.");
        }

        userRoleRepository.deleteByUser(patient);
        userRepository.delete(patient);
    }

    @Transactional(readOnly = true)
    public boolean isPatient(User user) {
        Role patientRole = roleRepository.findByLibelle(PATIENT_ROLE).orElse(null);
        return patientRole != null
                && userRoleRepository.existsByUserAndRole(user, patientRole);
    }
}
