package com.iit.stages.dto;

import com.iit.stages.model.enums.TypeLivrable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * DTO représentant un livrable déposé par l'étudiant pour son stage.
 */
public class LivrableDTO {

    private Long id;

    @NotBlank(message = "Le titre du livrable est obligatoire")
    @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères")
    private String titre;

    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    private String description;

    @NotBlank(message = "Le lien ou chemin du livrable est obligatoire")
    @Size(max = 500, message = "Le lien ne doit pas dépasser 500 caractères")
    private String urlLien;

    @NotNull(message = "Le type de livrable est obligatoire")
    private TypeLivrable type = TypeLivrable.AUTRE;

    private LocalDateTime dateDepot;

    @Size(max = 30, message = "La version ne doit pas dépasser 30 caractères")
    private String version;

    private String nomFichier;

    private Long stageId;

    public LivrableDTO() {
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

    public String getUrlLien() {
        return urlLien;
    }

    public void setUrlLien(String urlLien) {
        this.urlLien = urlLien;
    }

    public TypeLivrable getType() {
        return type;
    }

    public void setType(TypeLivrable type) {
        this.type = type;
    }

    public LocalDateTime getDateDepot() {
        return dateDepot;
    }

    public void setDateDepot(LocalDateTime dateDepot) {
        this.dateDepot = dateDepot;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getNomFichier() {
        return nomFichier;
    }

    public void setNomFichier(String nomFichier) {
        this.nomFichier = nomFichier;
    }

    public Long getStageId() {
        return stageId;
    }

    public void setStageId(Long stageId) {
        this.stageId = stageId;
    }
}
