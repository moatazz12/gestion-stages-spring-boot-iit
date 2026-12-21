package com.iit.stages.dto;

import com.iit.stages.model.enums.StatutEtape;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO de requête pour la validation ou le renvoi d'une étape par l'enseignant.
 */
public class ValidationEtapeRequestDTO {

    @NotNull(message = "Le statut de validation est obligatoire")
    private StatutEtape statut;

    @Size(max = 1000, message = "Le commentaire de validation ne doit pas dépasser 1000 caractères")
    private String commentaire;

    public ValidationEtapeRequestDTO() {
    }

    public ValidationEtapeRequestDTO(StatutEtape statut, String commentaire) {
        this.statut = statut;
        this.commentaire = commentaire;
    }

    public StatutEtape getStatut() {
        return statut;
    }

    public void setStatut(StatutEtape statut) {
        this.statut = statut;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }
}
