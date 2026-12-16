package com.patient.service;

import com.patient.entity.Consultation;
import com.patient.entity.MedecinPatient;
import com.patient.entity.Medicament;
import com.patient.entity.Ordonnance;
import com.patient.entity.Role;
import com.patient.entity.User;
import com.patient.repository.ConsultationRepository;
import com.patient.repository.MedecinPatientRepository;
import com.patient.repository.MedicamentRepository;
import com.patient.repository.OrdonnanceRepository;
import com.patient.repository.RoleRepository;
import com.patient.repository.UserRepository;
import com.patient.repository.UserRoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultationServiceTest {

    @Mock
    private ConsultationRepository consultationRepository;
    @Mock
    private MedecinPatientRepository medecinPatientRepository;
    @Mock
    private MedicamentRepository medicamentRepository;
    @Mock
    private OrdonnanceRepository ordonnanceRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private UserRoleRepository userRoleRepository;

    private ConsultationService consultationService;

    @BeforeEach
    void setUp() {
        consultationService = new ConsultationService(
                consultationRepository,
                medecinPatientRepository,
                medicamentRepository,
                ordonnanceRepository,
                userRepository,
                roleRepository,
                userRoleRepository);
    }

    @Test
    void createsConsultationPrescriptionAndDoctorPatientLink() {
        User doctor = new User();
        doctor.setId(2);
        User patient = new User();
        patient.setId(1);
        Role doctorRole = new Role();
        Role patientRole = new Role();
        when(userRepository.findById(2)).thenReturn(Optional.of(doctor));
        when(userRepository.findById(1)).thenReturn(Optional.of(patient));
        when(roleRepository.findByLibelle("medecin")).thenReturn(Optional.of(doctorRole));
        when(roleRepository.findByLibelle("patient")).thenReturn(Optional.of(patientRole));
        when(userRoleRepository.existsByUserAndRole(any(User.class), any(Role.class))).thenReturn(true);
        when(consultationRepository.save(any(Consultation.class))).thenAnswer(call -> call.getArgument(0));
        when(medecinPatientRepository.existsByMedecinIdAndPatientId(2, 1)).thenReturn(false);
        when(medecinPatientRepository.save(any(MedecinPatient.class))).thenAnswer(call -> call.getArgument(0));
        Medicament paracetamol = new Medicament();
        paracetamol.setNom("Paracetamol");
        when(medicamentRepository.existsById(101)).thenReturn(true);
        when(medicamentRepository.findById(101)).thenReturn(Optional.of(paracetamol));
        Medicament vitamine = new Medicament();
        vitamine.setNom("Vitamine C");
        when(medicamentRepository.existsById(102)).thenReturn(true);
        when(medicamentRepository.findById(102)).thenReturn(Optional.of(vitamine));
        when(ordonnanceRepository.save(any(Ordonnance.class))).thenAnswer(call -> call.getArgument(0));

        Consultation saved = consultationService.create(
                2,
                1,
                "120/80",
                new BigDecimal("70.50"),
                new BigDecimal("36.7"),
                72,
                List.of(
                        new MedicationPrescriptionInput(
                                101, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, 3),
                        new MedicationPrescriptionInput(
                                102, BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.ONE, 5)));

        assertEquals(patient, saved.getPatient());
        assertEquals(doctor, saved.getMedecin());
        assertEquals("120/80", saved.getTension());
        assertEquals(2, saved.getOrdonnance().getLignes().size());
        assertEquals("Paracetamol", saved.getOrdonnance().getLignes().get(0).getMedicament().getNom());
        assertEquals(3, saved.getOrdonnance().getLignes().get(0).getDureeJours());
        assertEquals("Vitamine C", saved.getOrdonnance().getLignes().get(1).getMedicament().getNom());

        ArgumentCaptor<MedecinPatient> linkCaptor = ArgumentCaptor.forClass(MedecinPatient.class);
        verify(medecinPatientRepository).save(linkCaptor.capture());
        assertEquals(doctor, linkCaptor.getValue().getMedecin());
        assertEquals(patient, linkCaptor.getValue().getPatient());
    }

    @Test
    void rejectsPrescriptionWithoutAnyDailyDoseBeforePersistingConsultation() {
        configureValidUsers();
        when(medicamentRepository.existsById(101)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> consultationService.create(
                2,
                1,
                "120/80",
                new BigDecimal("70.50"),
                new BigDecimal("36.7"),
                72,
                List.of(new MedicationPrescriptionInput(
                        101,
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        3))));

        verify(consultationRepository, never()).save(any(Consultation.class));
    }

    @Test
    void rejectsFractionalDailyDoseBeforePersistingConsultation() {
        configureValidUsers();
        when(medicamentRepository.existsById(101)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> consultationService.create(
                2,
                1,
                "120/80",
                new BigDecimal("70.50"),
                new BigDecimal("36.7"),
                72,
                List.of(new MedicationPrescriptionInput(
                        101,
                        new BigDecimal("0.5"),
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        3))));

        verify(consultationRepository, never()).save(any(Consultation.class));
    }

    @Test
    void rejectsUnknownMedicationBeforePersistingConsultation() {
        configureValidUsers();
        when(medicamentRepository.existsById(999)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> consultationService.create(
                2,
                1,
                "120/80",
                new BigDecimal("70.50"),
                new BigDecimal("36.7"),
                72,
                List.of(new MedicationPrescriptionInput(
                        999,
                        BigDecimal.ONE,
                        BigDecimal.ONE,
                        BigDecimal.ONE,
                        3))));

        verify(consultationRepository, never()).save(any(Consultation.class));
    }

    private void configureValidUsers() {
        User doctor = new User();
        User patient = new User();
        Role doctorRole = new Role();
        Role patientRole = new Role();
        when(userRepository.findById(2)).thenReturn(Optional.of(doctor));
        when(userRepository.findById(1)).thenReturn(Optional.of(patient));
        when(roleRepository.findByLibelle(anyString())).thenAnswer(call -> {
            String role = call.getArgument(0);
            return Optional.of("medecin".equals(role) ? doctorRole : patientRole);
        });
        when(userRoleRepository.existsByUserAndRole(any(User.class), any(Role.class))).thenReturn(true);
    }
}
