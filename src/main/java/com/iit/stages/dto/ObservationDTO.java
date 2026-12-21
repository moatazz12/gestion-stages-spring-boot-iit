package com.iit.stages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * DTO représentant une observation ou recommandation pédagogique sur un stage.
 */
public class ObservationDTO {

    private Long id;

    @NotBlank(message = "Le contenu de l'observation est obligatoire")
    @Size(max = 2000, message = "Le contenu ne doit pas dépasser 2000 caractères")
    private String contenu;

    @Size(max = 2000, message = "La recommandation ne doit pas dépasser 2000 caractères")
    private String recommandation;

    private LocalDateTime dateCreation;
    private boolean importante;
    private Long stageId;
    private Long auteurId;
    private String auteurNomComplet;

    public ObservationDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public String getRecommandation() {
        return recommandation;
    }

    public void setRecommandation(String recommandation) {
        this.recommandation = recommandation;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public boolean isImportante() {
        return importante;
    }

    public void setImportante(boolean importante) {
        this.importante = importante;
    }

    public Long getStageId() {
        return stageId;
    }

    public void setStageId(Long stageId) {
        this.stageId = stageId;
    }

    public Long getAuteurId() {
        return auteurId;
    }

    public void setAuteurId(Long auteurId) {
        this.auteurId = auteurId;
    }

    public String getAuteurNomComplet() {
        return auteurNomComplet;
    }

    public void setAuteurNomComplet(String auteurNomComplet) {
        this.auteurNomComplet = auteurNomComplet;
    }
}
