package com.patient.form;

public class ConsultationForm {

    private Integer patientId;
    private String patientLookup;
    private String tension;
    private Double poids;
    private Double temperature;
    private Integer bpm;
    private String prescriptionsJson;

    public Integer getPatientId() {
        return patientId;
    }

    public void setPatientId(Integer patientId) {
        this.patientId = patientId;
    }

    public String getPatientLookup() {
        return patientLookup;
    }

    public void setPatientLookup(String patientLookup) {
        this.patientLookup = patientLookup;
    }

    public String getTension() {
        return tension;
    }

    public void setTension(String tension) {
        this.tension = tension;
    }

    public Double getPoids() {
        return poids;
    }

    public void setPoids(Double poids) {
        this.poids = poids;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Integer getBpm() {
        return bpm;
    }

    public void setBpm(Integer bpm) {
        this.bpm = bpm;
    }

    public String getPrescriptionsJson() {
        return prescriptionsJson;
    }

    public void setPrescriptionsJson(String prescriptionsJson) {
        this.prescriptionsJson = prescriptionsJson;
    }
}
