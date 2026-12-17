package com.iit.stages.model;

import com.iit.stages.model.enums.StatutEtape;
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
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Étape de progression d'un stage (soumise par l'étudiant et validée par l'enseignant).
 */
@Entity
@Table(name = "etapes_progression")
public class EtapeProgression implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Min(value = 1, message = "L'ordre de l'étape doit être supérieur ou égal à 1")
    @Column(nullable = false)
    private int ordre;

    @NotBlank(message = "Le titre de l'étape est obligatoire")
    @Size(max = 150, message = "Le titre de l'étape ne doit pas dépasser 150 caractères")
    @Column(nullable = false, length = 150)
    private String titre;

    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    @Column(length = 1000)
    private String description;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "date_echeance")
    private LocalDate dateEcheance;

    @Column(name = "date_validation")
    private LocalDateTime dateValidation;

    @NotNull(message = "Le statut de l'étape est obligatoire")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutEtape statut = StatutEtape.A_FAIRE;

    @Size(max = 1000, message = "Le commentaire de validation ne doit pas dépasser 1000 caractères")
    @Column(name = "commentaire_validation", length = 1000)
    private String commentaireValidation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    public EtapeProgression() {
    }

    public EtapeProgression(int ordre, String titre, String description, LocalDate dateEcheance) {
        this.ordre = ordre;
        this.titre = titre;
        this.description = description;
        this.dateEcheance = dateEcheance;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getOrdre() {
        return ordre;
    }

    public void setOrdre(int ordre) {
        this.ordre = ordre;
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

    public LocalDate getDateEcheance() {
        return dateEcheance;
    }

    public void setDateEcheance(LocalDate dateEcheance) {
        this.dateEcheance = dateEcheance;
    }

    public LocalDateTime getDateValidation() {
        return dateValidation;
    }

    public void setDateValidation(LocalDateTime dateValidation) {
        this.dateValidation = dateValidation;
    }

    public StatutEtape getStatut() {
        return statut;
    }

    public void setStatut(StatutEtape statut) {
        this.statut = statut;
    }

    public String getCommentaireValidation() {
        return commentaireValidation;
    }

    public void setCommentaireValidation(String commentaireValidation) {
        this.commentaireValidation = commentaireValidation;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @Override
    public String toString() {
        return "EtapeProgression{id=" + id
                + ", ordre=" + ordre
                + ", titre='" + titre + '\''
                + ", statut=" + statut + '}';
    }
}
