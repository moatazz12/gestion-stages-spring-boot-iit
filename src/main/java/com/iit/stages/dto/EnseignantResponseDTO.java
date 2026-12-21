package com.iit.stages.dto;

/**
 * DTO de réponse exposant les données publiques d'un enseignant encadrant.
 */
public class EnseignantResponseDTO {

    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private boolean actif;
    private String matricule;
    private String specialite;
    private String grade;
    private int capaciteMaxEtudiants;
    private int nombreStagesEncadres;

    public EnseignantResponseDTO() {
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

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public int getCapaciteMaxEtudiants() {
        return capaciteMaxEtudiants;
    }

    public void setCapaciteMaxEtudiants(int capaciteMaxEtudiants) {
        this.capaciteMaxEtudiants = capaciteMaxEtudiants;
    }

    public int getNombreStagesEncadres() {
        return nombreStagesEncadres;
    }

    public void setNombreStagesEncadres(int nombreStagesEncadres) {
        this.nombreStagesEncadres = nombreStagesEncadres;
    }
}
