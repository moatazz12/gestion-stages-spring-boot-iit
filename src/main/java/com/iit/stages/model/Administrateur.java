package com.iit.stages.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;

/**
 * Administrateur pédagogique chargé de gérer étudiants, enseignants, entreprises et affectations.
 */
@Entity
@Table(name = "administrateurs")
@DiscriminatorValue("ADMIN")
public class Administrateur extends Utilisateur {

    private static final long serialVersionUID = 1L;

    @Size(max = 100, message = "Le département ne doit pas dépasser 100 caractères")
    @Column(length = 100)
    private String departement;

    @Size(max = 100, message = "La fonction ne doit pas dépasser 100 caractères")
    @Column(length = 100)
    private String fonction;

    public Administrateur() {
    }

    public Administrateur(String nom, String prenom, String email, String motDePasse, String telephone,
                          String departement, String fonction) {
        super(nom, prenom, email, motDePasse, telephone);
        this.departement = departement;
        this.fonction = fonction;
    }

    public String getDepartement() {
        return departement;
    }

    public void setDepartement(String departement) {
        this.departement = departement;
    }

    public String getFonction() {
        return fonction;
    }

    public void setFonction(String fonction) {
        this.fonction = fonction;
    }

    @Override
    public String toString() {
        return "Administrateur{id=" + getId()
                + ", email='" + getEmail() + '\''
                + ", departement='" + departement + '\''
                + ", fonction='" + fonction + "'}";
    }
}
