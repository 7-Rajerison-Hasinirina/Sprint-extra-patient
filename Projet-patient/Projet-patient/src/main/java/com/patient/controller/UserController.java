package com.patient.controller;

import annotations.ApiRest;
import annotations.AuthRequired;
import annotations.Controllers;
import annotations.RequestParam;
import annotations.RequiresRole;
import annotations.UrlMapping;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.patient.entity.Medicament;
import com.patient.entity.User;
import com.patient.form.ConsultationForm;
import com.patient.service.AuthenticationService;
import com.patient.service.ConsultationService;
import com.patient.service.MedicationPrescriptionInput;
import com.patient.service.MedicamentService;
import com.patient.service.PatientQrCodePublisher;
import com.patient.service.PatientService;
import com.patient.service.RoleService;
import com.patient.service.UserRoleService;
import com.patient.service.UserService;
import models.ModelView;
import models.MySession;

import java.math.BigDecimal;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controllers
public class UserController {

    private final PatientService patientService;
    private final ConsultationService consultationService;
    private final MedicamentService medicamentService;
    private final PatientQrCodePublisher patientQrCodePublisher;
    private final AuthenticationService authenticationService;
    private final UserService userService;
    private final RoleService roleService;
    private final UserRoleService userRoleService;

    public UserController(PatientService patientService,
            ConsultationService consultationService,
            MedicamentService medicamentService,
            PatientQrCodePublisher patientQrCodePublisher,
            AuthenticationService authenticationService,
            UserService userService,
            RoleService roleService,
            UserRoleService userRoleService) {
        this.patientService = patientService;
        this.consultationService = consultationService;
        this.medicamentService = medicamentService;
        this.patientQrCodePublisher = patientQrCodePublisher;
        this.authenticationService = authenticationService;
        this.userService = userService;
        this.roleService = roleService;
        this.userRoleService = userRoleService;
    }

    @UrlMapping(value = "/login", METHOD = "GET")
    public ModelView loginPage() {
        return new ModelView("/auth/login");
    }

    @UrlMapping(value = "/login", METHOD = "POST")
    public ModelView login(
            @RequestParam(value = "cin", required = true) String cin,
            @RequestParam(value = "mdp", required = true) String mdp,
            MySession session) {
        return authenticationService.authenticate(cin, mdp)
                .map(authenticatedUser -> {
                    session.set("user", authenticatedUser.cin());
                    session.set("userId", authenticatedUser.id());
                    session.set("role", authenticatedUser.role());
                    if ("patient".equals(authenticatedUser.role())) {
                        return fichePatient(session);
                    }
                    return liste();
                })
                .orElseGet(() -> {
                    ModelView modelView = new ModelView("/auth/login");
                    modelView.addAttribute("error", "CIN ou mot de passe incorrect.");
                    return modelView;
                });
    }

    @UrlMapping(value = "/logout", METHOD = "GET")
    public ModelView logout(MySession session) {
        session.invalidate();
        return new ModelView("/auth/login");
    }

    @AuthRequired(value = "user", loginPage = "/login")
    @RequiresRole(value = { "patient" }, accessDeniedPage = "/login")
    @UrlMapping(value = "/patients/fiche", METHOD = "GET")
    public ModelView fichePatient(MySession session) {
        return fiche(patientId(session), false);
    }

    @AuthRequired(value = "user", loginPage = "/login")
    @RequiresRole(value = { "medecin" }, accessDeniedPage = "/login")
    @UrlMapping(value = "/patients/fiche-medecin", METHOD = "GET")
    public ModelView fichePatientMedecin(@RequestParam(value = "id", required = true) Integer id) {
        return fiche(id, true);
    }

    private ModelView fiche(Integer id, boolean medecinView) {
        ModelView modelView = new ModelView("/patient/fiche-patient");
        patientService.findById(id).ifPresentOrElse(patient -> {
            modelView.addAttribute("patient", patient);
            modelView.addAttribute("qrCodePath",
                    "/cdn/patient/" + patient.getId() + "/QR-code/" + patient.getId() + "-qr-code.jpeg");
            modelView.addAttribute("consultations", consultationService.findHistoryByPatient(id));
            modelView.addAttribute("medecins", consultationService.findDoctorsByPatient(id));
            modelView.addAttribute("medecinView", medecinView);
        }, () -> modelView.addAttribute("error", "Patient introuvable."));
        return modelView;
    }

    @AuthRequired(value = "user", loginPage = "/login")
    @RequiresRole(value = { "medecin" }, accessDeniedPage = "/login")
    @UrlMapping(value = "/consultations/nouvelle", METHOD = "GET")
    public ModelView nouvelleConsultation(@RequestParam(value = "id", required = false) Integer patientId) {
        ModelView modelView = consultationForm(patientId);
        if (patientId != null && patientService.findById(patientId).isEmpty()) {
            modelView.addAttribute("error", "Patient introuvable.");
        }
        return modelView;
    }

    @AuthRequired(value = "user", loginPage = "/login")
    @RequiresRole(value = { "medecin" }, accessDeniedPage = "/login")
    @UrlMapping(value = "/consultations/creer", METHOD = "POST")
    public ModelView creerConsultation(ConsultationForm form, MySession session) {
        try {
            Integer medecinId = userId(session);
            List<MedicationPrescriptionInput> prescriptions = parseMedicationInputs(form.getPrescriptionsJson());
            consultationService.create(
                    medecinId,
                    form.getPatientId(),
                    form.getTension(),
                    decimalValue(form.getPoids()),
                    decimalValue(form.getTemperature()),
                    form.getBpm(),
                    prescriptions);
            ModelView modelView = fiche(form.getPatientId(), true);
            modelView.addAttribute("success", "Consultation et ordonnance enregistrées.");
            return modelView;
        } catch (IllegalArgumentException exception) {
            ModelView modelView = consultationForm(form.getPatientId());
            modelView.addAttribute("form", form);
            modelView.addAttribute("error", exception.getMessage());
            return modelView;
        }
    }

    private ModelView consultationForm(Integer patientId) {
        ModelView modelView = new ModelView("/consultation/formulaire");
        modelView.addAttribute("patients", patientService.findAll());
        modelView.addAttribute("medicaments", medicamentService.findAll());
        modelView.addAttribute("patientId", patientId);
        if (patientId != null) {
            patientService.findById(patientId)
                    .ifPresent(patient -> modelView.addAttribute("patientSelectionne", patient));
        }
        return modelView;
    }

    private List<MedicationPrescriptionInput> parseMedicationInputs(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("Ajoutez au moins un médicament à l'ordonnance.");
        }
        Type listType = TypeToken.getParameterized(List.class, MedicationPrescriptionInput.class).getType();
        try {
            List<MedicationPrescriptionInput> inputs = new Gson().fromJson(json, listType);
            if (inputs == null || inputs.isEmpty()) {
                throw new IllegalArgumentException("Ajoutez au moins un médicament à l'ordonnance.");
            }
            return inputs;
        } catch (JsonParseException exception) {
            throw new IllegalArgumentException("Le contenu de l'ordonnance est invalide.");
        }
    }

    @AuthRequired(value = "user", loginPage = "/login")
    @RequiresRole(value = { "medecin" }, accessDeniedPage = "/login")
    @ApiRest
    @UrlMapping(value = "/api/patients/rechercher", METHOD = "GET")
    public Map<String, Object> rechercherPatient(@RequestParam(value = "id", required = true) Integer id) {
        return patientService.findById(id)
                .<Map<String, Object>>map(patient -> {
                    Map<String, Object> result = new LinkedHashMap<>();
                    result.put("id", patient.getId());
                    result.put("nom", patient.getNom());
                    result.put("cin", patient.getCin());
                    return result;
                })
                .orElseGet(() -> Map.of("error", "Patient introuvable."));
    }

    @AuthRequired(value = "user", loginPage = "/login")
    @RequiresRole(value = { "medecin" }, accessDeniedPage = "/login")
    @ApiRest
    @UrlMapping(value = "/api/medicaments", METHOD = "GET")
    public List<Map<String, Object>> listeMedicaments() {
        return medicamentService.findAll().stream()
                .map(this::medicamentApiItem)
                .toList();
    }

    @AuthRequired(value = "user", loginPage = "/login")
    @RequiresRole(value = { "medecin" }, accessDeniedPage = "/login")
    @ApiRest
    @UrlMapping(value = "/api/medicaments/rechercher", METHOD = "GET")
    public Map<String, Object> rechercherMedicament(@RequestParam(value = "id", required = true) Integer id) {
        try {
            return medicamentApiItem(medicamentService.findById(id));
        } catch (IllegalArgumentException exception) {
            return Map.of("error", exception.getMessage());
        }
    }

    @AuthRequired(value = "user", loginPage = "/login")
    @RequiresRole(value = { "medecin" }, accessDeniedPage = "/login")
    @ApiRest
    @UrlMapping(value = "/api/medicaments/creer", METHOD = "POST")
    public Map<String, Object> creerMedicament(@RequestParam(value = "nom", required = true) String nom) {
        try {
            return medicamentApiItem(medicamentService.create(nom));
        } catch (IllegalArgumentException exception) {
            return Map.of("error", exception.getMessage());
        }
    }

    private Map<String, Object> medicamentApiItem(Medicament medicament) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", medicament.getId());
        item.put("nom", medicament.getNom());
        return item;
    }

    private BigDecimal decimalValue(Double value) {
        return value == null ? null : BigDecimal.valueOf(value);
    }

    private Integer userId(MySession session) {
        Object id = session.get("userId");
        if (!(id instanceof Integer)) {
            throw new IllegalStateException("La session ne contient pas d'identifiant valide.");
        }
        return (Integer) id;
    }

    private Integer patientId(MySession session) {
        Object id = session.get("userId");
        if (!(id instanceof Integer)) {
            throw new IllegalStateException("La session patient ne contient pas d'identifiant valide.");
        }
        return (Integer) id;
    }

    @AuthRequired(value = "user", loginPage = "/login")
    @RequiresRole(value = { "medecin" }, accessDeniedPage = "/login")
    @UrlMapping(value = "/patients", METHOD = "GET")
    public ModelView liste() {
        ModelView modelView = new ModelView("/patient/liste");
        modelView.addAttribute("patients", patientService.findAll());
        return modelView;
    }

    @AuthRequired(value = "user", loginPage = "/login")
    @RequiresRole(value = { "medecin" }, accessDeniedPage = "/login")
    @UrlMapping(value = "/users/nouveau", METHOD = "GET")
    public ModelView nouveau() {
        ModelView modelView = new ModelView("/patient/formulaire");
        modelView.addAttribute("roles", roleService.findAll());
        return modelView;
    }

    @AuthRequired(value = "user", loginPage = "/login")
    @RequiresRole(value = { "medecin" }, accessDeniedPage = "/login")
    @UrlMapping(value = "/users/inserer", METHOD = "POST")
    public ModelView insererUser(@RequestParam(value = "nom", required = true) String nom,
            @RequestParam(value = "dateNaissance", required = true) String dateNaissance,
            @RequestParam(value = "adresse", required = true) String adresse,
            @RequestParam(value = "cin", required = true) String cin,
            @RequestParam(value = "telephone", required = true) String telephone,
            @RequestParam(value = "mdp", required = true) String mdp,
            @RequestParam(value = "roleId", required = true) Integer roleId) {
        User user = new User();
        user.setNom(nom);
        user.setDateNaissance(LocalDate.parse(dateNaissance));
        user.setAdresse(adresse);
        user.setCin(cin);
        user.setTelephone(telephone);
        user.setMdp(mdp);

        User savedUser = userService.create(user);
        userRoleService.assignRole(savedUser.getId(), roleId);
        roleService.findById(roleId).ifPresent(role -> {
            if ("patient".equalsIgnoreCase(role.getLibelle())) {
                patientQrCodePublisher.publishPatientCreated(savedUser.getId());
            }
        });

        ModelView modelView = new ModelView("/patient/liste");
        modelView.addAttribute("patients", patientService.findAll());
        modelView.addAttribute("success", "Utilisateur ajouté avec succès.");
        return modelView;
    }

    @ApiRest
    @UrlMapping(value = "/api/patients", METHOD = "GET")
    public List<Map<String, Object>> listeApi() {
        List<Map<String, Object>> patients = new ArrayList<>();
        for (User patient : patientService.findAll()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", patient.getId());
            item.put("nom", patient.getNom());
            item.put("dateNaissance", patient.getDateNaissance().toString());
            item.put("adresse", patient.getAdresse());
            item.put("cin", patient.getCin());
            item.put("telephone", patient.getTelephone());
            patients.add(item);
        }
        return patients;
    }

    @AuthRequired(value = "user", loginPage = "/login")
    @RequiresRole(value = { "medecin" }, accessDeniedPage = "/login")
    @UrlMapping(value = "/patients/supprimer", METHOD = "POST")
    public ModelView supprimer(@RequestParam(value = "id", required = true) Integer id) {
        patientService.deleteById(id);
        ModelView modelView = new ModelView("/patient/liste");
        modelView.addAttribute("patients", patientService.findAll());
        return modelView;
    }

    @AuthRequired(value = "user", loginPage = "/login")
    @RequiresRole(value = { "medecin" }, accessDeniedPage = "/login")
    @UrlMapping(value = "/patients/inserer", METHOD = "POST")
    public ModelView inserer(@RequestParam(value = "nom", required = true) String nom,
            @RequestParam(value = "dateNaissance", required = true) String dateNaissance,
            @RequestParam(value = "adresse", required = true) String adresse,
            @RequestParam(value = "cin", required = true) String cin,
            @RequestParam(value = "telephone", required = true) String telephone,
            @RequestParam(value = "mdp", required = true) String mdp) {
        User patient = new User();
        patient.setNom(nom);
        patient.setDateNaissance(LocalDate.parse(dateNaissance));
        patient.setAdresse(adresse);
        patient.setCin(cin);
        patient.setTelephone(telephone);
        patient.setMdp(mdp);
        User savedPatient = patientService.create(patient);
        patientQrCodePublisher.publishPatientCreated(savedPatient.getId());

        ModelView modelView = new ModelView("/patient/liste");
        modelView.addAttribute("patients", patientService.findAll());
        modelView.addAttribute("success", "Patient ajouté. Le QR code est en cours de génération.");
        return modelView;
    }

    @AuthRequired(value = "user", loginPage = "/login")
    @RequiresRole(value = { "medecin" }, accessDeniedPage = "/login")
    @UrlMapping(value = "/patients/modifier", METHOD = "GET")
    public ModelView modifierForm(@RequestParam(value = "id", required = true) Integer id) {
        ModelView modelView = new ModelView("/patient/modifier");
        patientService.findById(id).ifPresentOrElse(
                patient -> modelView.addAttribute("patient", patient),
                () -> modelView.addAttribute("error", "Patient introuvable."));
        return modelView;
    }

    @AuthRequired(value = "user", loginPage = "/login")
    @RequiresRole(value = { "medecin" }, accessDeniedPage = "/login")
    @UrlMapping(value = "/patients/modifier", METHOD = "POST")
    public ModelView modifier(@RequestParam(value = "id", required = true) Integer id,
            @RequestParam(value = "nom", required = true) String nom,
            @RequestParam(value = "dateNaissance", required = true) String dateNaissance,
            @RequestParam(value = "adresse", required = true) String adresse,
            @RequestParam(value = "cin", required = true) String cin,
            @RequestParam(value = "telephone", required = true) String telephone) {
        ModelView modelView = new ModelView("/patient/liste");
        try {
            User patient = new User();
            patient.setNom(nom);
            patient.setDateNaissance(LocalDate.parse(dateNaissance));
            patient.setAdresse(adresse);
            patient.setCin(cin);
            patient.setTelephone(telephone);
            patientService.update(id, patient);

            modelView.addAttribute("patients", patientService.findAll());
            modelView.addAttribute("success", "Patient modifié avec succès.");
        } catch (IllegalArgumentException exception) {
            modelView.addAttribute("patients", patientService.findAll());
            modelView.addAttribute("error", exception.getMessage());
        }
        return modelView;
    }
}
