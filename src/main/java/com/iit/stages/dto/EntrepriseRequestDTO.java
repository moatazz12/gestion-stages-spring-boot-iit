package com.iit.stages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de requête pour la création ou la mise à jour d'une entreprise d'accueil.
 */
public class EntrepriseRequestDTO {

    @NotBlank(message = "Le nom de l'entreprise est obligatoire")
    @Size(max = 120, message = "Le nom ne doit pas dépasser 120 caractères")
    private String nom;

    @Size(max = 100, message = "Le secteur ne doit pas dépasser 100 caractères")
    private String secteur;

    @Size(max = 255, message = "L'adresse ne doit pas dépasser 255 caractères")
    private String adresse;

    @Size(max = 80, message = "La ville ne doit pas dépasser 80 caractères")
    private String ville;

    @Email(message = "Le format de l'email de contact est invalide")
    @Size(max = 120, message = "L'email ne doit pas dépasser 120 caractères")
    private String emailContact;

    @Size(max = 30, message = "Le téléphone ne doit pas dépasser 30 caractères")
    private String telephone;

    @Size(max = 200, message = "Le site web ne doit pas dépasser 200 caractères")
    private String siteWeb;

    @Size(max = 100, message = "Le nom du tuteur ne doit pas dépasser 100 caractères")
    private String tuteurEntreprise;

    private boolean partenaire = true;

    public EntrepriseRequestDTO() {
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getSecteur() {
        return secteur;
    }

    public void setSecteur(String secteur) {
        this.secteur = secteur;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getEmailContact() {
        return emailContact;
    }

    public void setEmailContact(String emailContact) {
        this.emailContact = emailContact;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getSiteWeb() {
        return siteWeb;
    }

    public void setSiteWeb(String siteWeb) {
        this.siteWeb = siteWeb;
    }

    public String getTuteurEntreprise() {
        return tuteurEntreprise;
    }

    public void setTuteurEntreprise(String tuteurEntreprise) {
        this.tuteurEntreprise = tuteurEntreprise;
    }

    public boolean isPartenaire() {
        return partenaire;
    }

    public void setPartenaire(boolean partenaire) {
        this.partenaire = partenaire;
    }
}
