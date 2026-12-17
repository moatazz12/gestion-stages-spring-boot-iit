package com.iit.stages.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

/**
 * Étudiant stagiaire réalisant un ou plusieurs stages suivis par l'établissement.
 */
@Entity
@Table(name = "etudiants")
@DiscriminatorValue("ETUDIANT")
public class Etudiant extends Utilisateur {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "Le numéro de carte étudiant est obligatoire")
    @Size(max = 40, message = "Le numéro de carte ne doit pas dépasser 40 caractères")
    @Column(name = "numero_carte", nullable = false, unique = true, length = 40)
    private String numeroCarte;

    @NotBlank(message = "La filière est obligatoire")
    @Size(max = 100, message = "La filière ne doit pas dépasser 100 caractères")
    @Column(nullable = false, length = 100)
    private String filiere;

    @Size(max = 60, message = "Le niveau ne doit pas dépasser 60 caractères")
    @Column(length = 60)
    private String niveau;

    @Size(max = 20, message = "La promotion ne doit pas dépasser 20 caractères")
    @Column(length = 20)
    private String promotion;

    @OneToMany(mappedBy = "etudiant", fetch = FetchType.LAZY)
    private List<Stage> stages = new ArrayList<>();

    public Etudiant() {
    }

    public Etudiant(String nom, String prenom, String email, String motDePasse, String telephone,
                    String numeroCarte, String filiere, String niveau, String promotion) {
        super(nom, prenom, email, motDePasse, telephone);
        this.numeroCarte = numeroCarte;
        this.filiere = filiere;
        this.niveau = niveau;
        this.promotion = promotion;
    }

    public String getNumeroCarte() {
        return numeroCarte;
    }

    public void setNumeroCarte(String numeroCarte) {
        this.numeroCarte = numeroCarte;
    }

    public String getFiliere() {
        return filiere;
    }

    public void setFiliere(String filiere) {
        this.filiere = filiere;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }

    public String getPromotion() {
        return promotion;
    }

    public void setPromotion(String promotion) {
        this.promotion = promotion;
    }

    public List<Stage> getStages() {
        return stages;
    }

    public void setStages(List<Stage> stages) {
        this.stages = stages;
    }

    @Override
    public String toString() {
        return "Etudiant{id=" + getId()
                + ", numeroCarte='" + numeroCarte + '\''
                + ", filiere='" + filiere + '\''
                + ", niveau='" + niveau + '\''
                + ", promotion='" + promotion + "'}";
    }
}
