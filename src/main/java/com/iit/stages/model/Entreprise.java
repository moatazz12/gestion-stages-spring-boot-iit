package com.iit.stages.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Entreprise d'accueil recevant des étudiants en stage.
 */
@Entity
@Table(name = "entreprises")
public class Entreprise implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom de l'entreprise est obligatoire")
    @Size(max = 120, message = "Le nom ne doit pas dépasser 120 caractères")
    @Column(nullable = false, length = 120)
    private String nom;

    @Size(max = 100, message = "Le secteur ne doit pas dépasser 100 caractères")
    @Column(length = 100)
    private String secteur;

    @Size(max = 255, message = "L'adresse ne doit pas dépasser 255 caractères")
    @Column(length = 255)
    private String adresse;

    @Size(max = 80, message = "La ville ne doit pas dépasser 80 caractères")
    @Column(length = 80)
    private String ville;

    @Email(message = "Le format de l'email de contact est invalide")
    @Size(max = 120, message = "L'email ne doit pas dépasser 120 caractères")
    @Column(name = "email_contact", length = 120)
    private String emailContact;

    @Size(max = 30, message = "Le téléphone ne doit pas dépasser 30 caractères")
    @Column(length = 30)
    private String telephone;

    @Size(max = 200, message = "Le site web ne doit pas dépasser 200 caractères")
    @Column(name = "site_web", length = 200)
    private String siteWeb;

    @Size(max = 100, message = "Le nom du tuteur ne doit pas dépasser 100 caractères")
    @Column(name = "tuteur_entreprise", length = 100)
    private String tuteurEntreprise;

    @Column(nullable = false)
    private boolean partenaire = true;

    @OneToMany(mappedBy = "entreprise", fetch = FetchType.LAZY)
    private List<Stage> stages = new ArrayList<>();

    public Entreprise() {
    }

    public Entreprise(String nom, String secteur, String adresse, String ville,
                      String emailContact, String telephone, String tuteurEntreprise) {
        this.nom = nom;
        this.secteur = secteur;
        this.adresse = adresse;
        this.ville = ville;
        this.emailContact = emailContact;
        this.telephone = telephone;
        this.tuteurEntreprise = tuteurEntreprise;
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

    public List<Stage> getStages() {
        return stages;
    }

    public void setStages(List<Stage> stages) {
        this.stages = stages;
    }

    @Override
    public String toString() {
        return "Entreprise{id=" + id
                + ", nom='" + nom + '\''
                + ", ville='" + ville + '\''
                + ", partenaire=" + partenaire + '}';
    }
}
