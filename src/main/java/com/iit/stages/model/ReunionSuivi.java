package com.iit.stages.model;

import com.iit.stages.model.enums.StatutReunion;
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
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Réunion de suivi planifiée ou réalisée dans le cadre de l'encadrement d'un stage.
 */
@Entity
@Table(name = "reunions_suivi")
public class ReunionSuivi implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "La date et l'heure de la réunion sont obligatoires")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @Column(name = "date_reunion", nullable = false)
    private LocalDateTime dateReunion;

    @NotBlank(message = "Le sujet de la réunion est obligatoire")
    @Size(max = 150, message = "Le sujet ne doit pas dépasser 150 caractères")
    @Column(nullable = false, length = 150)
    private String sujet;

    @Size(max = 255, message = "Le lieu ou le lien ne doit pas dépasser 255 caractères")
    @Column(name = "lieu_ou_lien", length = 255)
    private String lieuOuLien;

    @Size(max = 2000, message = "Le compte-rendu ne doit pas dépasser 2000 caractères")
    @Column(name = "compte_rendu", length = 2000)
    private String compteRendu;

    @NotNull(message = "Le statut de la réunion est obligatoire")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutReunion statut = StatutReunion.PLANIFIEE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    public ReunionSuivi() {
    }

    public ReunionSuivi(LocalDateTime dateReunion, String sujet, String lieuOuLien, String compteRendu) {
        this.dateReunion = dateReunion;
        this.sujet = sujet;
        this.lieuOuLien = lieuOuLien;
        this.compteRendu = compteRendu;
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

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @Override
    public String toString() {
        return "ReunionSuivi{id=" + id
                + ", dateReunion=" + dateReunion
                + ", sujet='" + sujet + '\''
                + ", statut=" + statut + '}';
    }
}
