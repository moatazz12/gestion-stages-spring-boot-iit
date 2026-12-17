package com.iit.stages.model;

import com.iit.stages.model.enums.StatutStage;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Entité centrale représentant un stage universitaire et l'ensemble de son suivi.
 */
@Entity
@Table(name = "stages")
public class Stage implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre du stage est obligatoire")
    @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères")
    @Column(nullable = false, length = 150)
    private String titre;

    @Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères")
    @Column(length = 2000)
    private String description;

    @Size(max = 300, message = "La liste des technologies ne doit pas dépasser 300 caractères")
    @Column(length = 300)
    private String technologies;

    @NotNull(message = "La date de début est obligatoire")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @NotNull(message = "Le statut du stage est obligatoire")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutStage statut = StatutStage.EN_ATTENTE;

    @Min(value = 0, message = "L'avancement ne peut pas être négatif")
    @Max(value = 100, message = "L'avancement ne peut pas dépasser 100 %")
    @Column(name = "pourcentage_avancement", nullable = false)
    private int pourcentageAvancement = 0;

    @Size(max = 1500, message = "La déclaration d'avancement ne doit pas dépasser 1500 caractères")
    @Column(name = "derniere_declaration_avancement", length = 1500)
    private String derniereDeclarationAvancement;

    @Column(name = "date_dernier_avancement")
    private LocalDateTime dateDernierAvancement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enseignant_id")
    private Enseignant enseignant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entreprise_id", nullable = false)
    private Entreprise entreprise;

    @OneToOne(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private EvaluationStage evaluation;

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("ordre ASC")
    private List<EtapeProgression> etapes = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("dateReunion DESC")
    private List<ReunionSuivi> reunions = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("dateCreation DESC")
    private List<Observation> observations = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("dateDepot DESC")
    private List<Livrable> livrables = new ArrayList<>();

    public Stage() {
    }

    public Stage(String titre, String description, String technologies, LocalDate dateDebut, LocalDate dateFin,
                 Etudiant etudiant, Entreprise entreprise) {
        this.titre = titre;
        this.description = description;
        this.technologies = technologies;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.etudiant = etudiant;
        this.entreprise = entreprise;
    }

    public void ajouterEtape(EtapeProgression etape) {
        if (etape != null) {
            etapes.add(etape);
            etape.setStage(this);
        }
    }

    public void ajouterReunion(ReunionSuivi reunion) {
        if (reunion != null) {
            reunions.add(reunion);
            reunion.setStage(this);
        }
    }

    public void ajouterObservation(Observation observation) {
        if (observation != null) {
            observations.add(observation);
            observation.setStage(this);
        }
    }

    public void ajouterLivrable(Livrable livrable) {
        if (livrable != null) {
            livrables.add(livrable);
            livrable.setStage(this);
        }
    }

    public void definirEvaluation(EvaluationStage evaluation) {
        this.evaluation = evaluation;
        if (evaluation != null) {
            evaluation.setStage(this);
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

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant etudiant) {
        this.etudiant = etudiant;
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public void setEnseignant(Enseignant enseignant) {
        this.enseignant = enseignant;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public void setEntreprise(Entreprise entreprise) {
        this.entreprise = entreprise;
    }

    public EvaluationStage getEvaluation() {
        return evaluation;
    }

    public void setEvaluation(EvaluationStage evaluation) {
        this.evaluation = evaluation;
    }

    public List<EtapeProgression> getEtapes() {
        return etapes;
    }

    public void setEtapes(List<EtapeProgression> etapes) {
        this.etapes = etapes;
    }

    public List<ReunionSuivi> getReunions() {
        return reunions;
    }

    public void setReunions(List<ReunionSuivi> reunions) {
        this.reunions = reunions;
    }

    public List<Observation> getObservations() {
        return observations;
    }

    public void setObservations(List<Observation> observations) {
        this.observations = observations;
    }

    public List<Livrable> getLivrables() {
        return livrables;
    }

    public void setLivrables(List<Livrable> livrables) {
        this.livrables = livrables;
    }

    @Override
    public String toString() {
        return "Stage{id=" + id
                + ", titre='" + titre + '\''
                + ", statut=" + statut
                + ", pourcentageAvancement=" + pourcentageAvancement + '}';
    }
}
