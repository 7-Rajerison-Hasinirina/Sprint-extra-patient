package com.patient.controller;

import annotations.ApiRest;
import annotations.AuthRequired;
import annotations.Controllers;
import annotations.RequestParam;
import annotations.RequiresRole;
import annotations.UrlMapping;
import com.patient.entity.User;
import com.patient.service.AuthenticationService;
import com.patient.service.PatientService;
import com.patient.service.PatientQrCodePublisher;
import com.patient.service.RoleService;
import com.patient.service.UserRoleService;
import com.patient.service.UserService;
import models.ModelView;
import models.MySession;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controllers
public class UserController {

    private final PatientService patientService;
    private final PatientQrCodePublisher patientQrCodePublisher;
    private final AuthenticationService authenticationService;
    private final UserService userService;
    private final RoleService roleService;
    private final UserRoleService userRoleService;

    public UserController(PatientService patientService,
            PatientQrCodePublisher patientQrCodePublisher,
            AuthenticationService authenticationService,
            UserService userService,
            RoleService roleService,
            UserRoleService userRoleService) {
        this.patientService = patientService;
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
        return fiche(patientId(session));
    }

    @AuthRequired(value = "user", loginPage = "/login")
    @RequiresRole(value = { "medecin" }, accessDeniedPage = "/login")
    @UrlMapping(value = "/patients/fiche-medecin", METHOD = "GET")
    public ModelView fichePatientMedecin(@RequestParam(value = "id", required = true) Integer id) {
        return fiche(id);
    }

    private ModelView fiche(Integer id) {
        ModelView modelView = new ModelView("/patient/fiche-patient");
        patientService.findById(id).ifPresentOrElse(patient -> {
            modelView.addAttribute("patient", patient);
            modelView.addAttribute("qrCodePath",
                    "/cdn/patient/" + patient.getId() + "/QR-code/" + patient.getId() + "-qr-code.jpeg");
        }, () -> modelView.addAttribute("error", "Patient introuvable."));
        return modelView;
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
