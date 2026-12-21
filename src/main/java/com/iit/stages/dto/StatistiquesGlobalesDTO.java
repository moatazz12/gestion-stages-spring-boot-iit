package com.iit.stages.dto;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DTO exposant les statistiques globales des stages pour le tableau de bord CSR.
 */
public class StatistiquesGlobalesDTO {

    private long totalEtudiants;
    private long totalEnseignants;
    private long totalEntreprises;
    private long totalStages;
    private long stagesSansEncadrant;
    private double progressionMoyenne;
    private Map<String, Long> stagesParStatut = new LinkedHashMap<>();
    private Map<String, Long> stagesParEntreprise = new LinkedHashMap<>();
    private Map<String, Long> stagesParFiliere = new LinkedHashMap<>();

    public StatistiquesGlobalesDTO() {
    }

    public long getTotalEtudiants() {
        return totalEtudiants;
    }

    public void setTotalEtudiants(long totalEtudiants) {
        this.totalEtudiants = totalEtudiants;
    }

    public long getTotalEnseignants() {
        return totalEnseignants;
    }

    public void setTotalEnseignants(long totalEnseignants) {
        this.totalEnseignants = totalEnseignants;
    }

    public long getTotalEntreprises() {
        return totalEntreprises;
    }

    public void setTotalEntreprises(long totalEntreprises) {
        this.totalEntreprises = totalEntreprises;
    }

    public long getTotalStages() {
        return totalStages;
    }

    public void setTotalStages(long totalStages) {
        this.totalStages = totalStages;
    }

    public long getStagesSansEncadrant() {
        return stagesSansEncadrant;
    }

    public void setStagesSansEncadrant(long stagesSansEncadrant) {
        this.stagesSansEncadrant = stagesSansEncadrant;
    }

    public double getProgressionMoyenne() {
        return progressionMoyenne;
    }

    public void setProgressionMoyenne(double progressionMoyenne) {
        this.progressionMoyenne = progressionMoyenne;
    }

    public Map<String, Long> getStagesParStatut() {
        return stagesParStatut;
    }

    public void setStagesParStatut(Map<String, Long> stagesParStatut) {
        this.stagesParStatut = stagesParStatut != null ? stagesParStatut : new LinkedHashMap<>();
    }

    public Map<String, Long> getStagesParEntreprise() {
        return stagesParEntreprise;
    }

    public void setStagesParEntreprise(Map<String, Long> stagesParEntreprise) {
        this.stagesParEntreprise = stagesParEntreprise != null ? stagesParEntreprise : new LinkedHashMap<>();
    }

    public Map<String, Long> getStagesParFiliere() {
        return stagesParFiliere;
    }

    public void setStagesParFiliere(Map<String, Long> stagesParFiliere) {
        this.stagesParFiliere = stagesParFiliere != null ? stagesParFiliere : new LinkedHashMap<>();
    }
}
