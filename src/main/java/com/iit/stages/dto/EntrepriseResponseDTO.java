package com.iit.stages.dto;

/**
 * DTO de réponse exposant les informations d'une entreprise d'accueil.
 */
public class EntrepriseResponseDTO {

    private Long id;
    private String nom;
    private String secteur;
    private String adresse;
    private String ville;
    private String emailContact;
    private String telephone;
    private String siteWeb;
    private String tuteurEntreprise;
    private boolean partenaire;

    public EntrepriseResponseDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
