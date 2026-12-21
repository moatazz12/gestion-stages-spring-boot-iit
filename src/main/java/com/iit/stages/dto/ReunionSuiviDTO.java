package com.iit.stages.dto;

import com.iit.stages.model.enums.StatutReunion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * DTO représentant une réunion de suivi de stage (requête et réponse).
 */
public class ReunionSuiviDTO {

    private Long id;

    @NotNull(message = "La date et l'heure de la réunion sont obligatoires")
    private LocalDateTime dateReunion;

    @NotBlank(message = "Le sujet de la réunion est obligatoire")
    @Size(max = 150, message = "Le sujet ne doit pas dépasser 150 caractères")
    private String sujet;

    @Size(max = 255, message = "Le lieu ou le lien ne doit pas dépasser 255 caractères")
    private String lieuOuLien;

    @Size(max = 2000, message = "Le compte-rendu ne doit pas dépasser 2000 caractères")
    private String compteRendu;

    private StatutReunion statut = StatutReunion.PLANIFIEE;

    private Long stageId;

    public ReunionSuiviDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDateReunion() {
        return dateReunion;
    }

    public void setDateReunion(LocalDateTime dateReunion) {
        this.dateReunion = dateReunion;
    }

    public String getSujet() {
        return sujet;
    }

    public void setSujet(String sujet) {
        this.sujet = sujet;
    }

    public String getLieuOuLien() {
        return lieuOuLien;
    }

    public void setLieuOuLien(String lieuOuLien) {
        this.lieuOuLien = lieuOuLien;
    }

    public String getCompteRendu() {
        return compteRendu;
    }

    public void setCompteRendu(String compteRendu) {
        this.compteRendu = compteRendu;
    }

    public StatutReunion getStatut() {
        return statut;
    }

    public void setStatut(StatutReunion statut) {
        this.statut = statut;
    }

    public Long getStageId() {
        return stageId;
    }

    public void setStageId(Long stageId) {
        this.stageId = stageId;
    }
}
