package com.iit.stages.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * DTO de requête pour la déclaration d'avancement d'un stage par l'étudiant.
 */
public class AvancementRequestDTO {

    @Min(value = 0, message = "L'avancement ne peut pas être négatif")
    @Max(value = 100, message = "L'avancement ne peut pas dépasser 100 %")
    private int pourcentage;

    @Size(max = 1500, message = "Le commentaire d'avancement ne doit pas dépasser 1500 caractères")
    private String commentaire;

    public AvancementRequestDTO() {
    }

    public AvancementRequestDTO(int pourcentage, String commentaire) {
        this.pourcentage = pourcentage;
        this.commentaire = commentaire;
    }

    public int getPourcentage() {
        return pourcentage;
    }

    public void setPourcentage(int pourcentage) {
        this.pourcentage = pourcentage;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }
}
