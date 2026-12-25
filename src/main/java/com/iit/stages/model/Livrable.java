package com.iit.stages.model;

import com.iit.stages.model.enums.TypeLivrable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Livrable (rapport, cahier des charges, dépôt code, présentation) déposé par l'étudiant.
 */
@Entity
@Table(name = "livrables")
public class Livrable implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre du livrable est obligatoire")
    @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères")
    @Column(nullable = false, length = 150)
    private String titre;

    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    @Column(length = 1000)
    private String description;

    @NotBlank(message = "Le lien ou chemin du livrable est obligatoire")
    @Size(max = 500, message = "Le lien ne doit pas dépasser 500 caractères")
    @Column(name = "url_lien", nullable = false, length = 500)
    private String urlLien;

    @NotNull(message = "Le type de livrable est obligatoire")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TypeLivrable type = TypeLivrable.AUTRE;

    @Column(name = "date_depot", updatable = false)
    private LocalDateTime dateDepot;

    @Size(max = 30, message = "La version ne doit pas dépasser 30 caractères")
    @Column(length = 30)
    private String version;

    @Size(max = 255, message = "Le nom de fichier ne doit pas dépasser 255 caractères")
    @Column(name = "nom_fichier", length = 255)
    private String nomFichier;

    @Size(max = 500, message = "Le chemin de fichier ne doit pas dépasser 500 caractères")
    @Column(name = "chemin_fichier", length = 500)
    private String cheminFichier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    public Livrable() {
    }

    public Livrable(String titre, String description, String urlLien, TypeLivrable type, String version) {
        this.titre = titre;
        this.description = description;
        this.urlLien = urlLien;
        this.type = type != null ? type : TypeLivrable.AUTRE;
        this.version = version;
    }

    @PrePersist
    protected void onCreate() {
        if (this.dateDepot == null) {
            this.dateDepot = LocalDateTime.now();
        }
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

    public String getCheminFichier() {
        return cheminFichier;
    }

    public void setCheminFichier(String cheminFichier) {
        this.cheminFichier = cheminFichier;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @Override
    public String toString() {
        return "Livrable{id=" + id
                + ", titre='" + titre + '\''
                + ", type=" + type
                + ", version='" + version + "'}";
    }
}
