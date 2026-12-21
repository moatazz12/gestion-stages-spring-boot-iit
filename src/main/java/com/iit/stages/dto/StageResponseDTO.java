package com.iit.stages.dto;

import com.iit.stages.model.enums.StatutStage;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO de réponse exposant les informations complètes d'un stage (compatible JSON et XML).
 */
public class StageResponseDTO {

    private Long id;
    private String titre;
    private String description;
    private String technologies;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutStage statut;
    private int pourcentageAvancement;
    private String derniereDeclarationAvancement;
    private LocalDateTime dateDernierAvancement;

    private Long etudiantId;
    private String etudiantNomComplet;
    private String etudiantNumeroCarte;
    private String etudiantFiliere;

    private Long enseignantId;
    private String enseignantNomComplet;

    private Long entrepriseId;
    private String entrepriseNom;

    public StageResponseDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTechnologies() {
        return technologies;
    }

    public void setTechnologies(String technologies) {
        this.technologies = technologies;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public StatutStage getStatut() {
        return statut;
    }

    public void setStatut(StatutStage statut) {
        this.statut = statut;
    }

    public int getPourcentageAvancement() {
        return pourcentageAvancement;
    }

    public void setPourcentageAvancement(int pourcentageAvancement) {
        this.pourcentageAvancement = pourcentageAvancement;
    }

    public String getDerniereDeclarationAvancement() {
        return derniereDeclarationAvancement;
    }

    public void setDerniereDeclarationAvancement(String derniereDeclarationAvancement) {
        this.derniereDeclarationAvancement = derniereDeclarationAvancement;
    }

    public LocalDateTime getDateDernierAvancement() {
        return dateDernierAvancement;
    }

    public void setDateDernierAvancement(LocalDateTime dateDernierAvancement) {
        this.dateDernierAvancement = dateDernierAvancement;
    }

    public Long getEtudiantId() {
        return etudiantId;
    }

    public void setEtudiantId(Long etudiantId) {
        this.etudiantId = etudiantId;
    }

    public String getEtudiantNomComplet() {
        return etudiantNomComplet;
    }

    public void setEtudiantNomComplet(String etudiantNomComplet) {
        this.etudiantNomComplet = etudiantNomComplet;
    }

    public String getEtudiantNumeroCarte() {
        return etudiantNumeroCarte;
    }

    public void setEtudiantNumeroCarte(String etudiantNumeroCarte) {
        this.etudiantNumeroCarte = etudiantNumeroCarte;
    }

    public String getEtudiantFiliere() {
        return etudiantFiliere;
    }

    public void setEtudiantFiliere(String etudiantFiliere) {
        this.etudiantFiliere = etudiantFiliere;
    }

    public Long getEnseignantId() {
        return enseignantId;
    }

    public void setEnseignantId(Long enseignantId) {
        this.enseignantId = enseignantId;
    }

    public String getEnseignantNomComplet() {
        return enseignantNomComplet;
    }

    public void setEnseignantNomComplet(String enseignantNomComplet) {
        this.enseignantNomComplet = enseignantNomComplet;
    }

    public Long getEntrepriseId() {
        return entrepriseId;
    }

    public void setEntrepriseId(Long entrepriseId) {
        this.entrepriseId = entrepriseId;
    }

    public String getEntrepriseNom() {
        return entrepriseNom;
    }

    public void setEntrepriseNom(String entrepriseNom) {
        this.entrepriseNom = entrepriseNom;
    }
}
