package com.iit.stages.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Évaluation finale associée en relation 1-1 à un stage.
 */
@Entity
@Table(name = "evaluations_stages")
public class EvaluationStage implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @DecimalMin(value = "0.0", message = "La note minimale est 0")
    @DecimalMax(value = "20.0", message = "La note maximale est 20")
    @Column(name = "note_encadrant")
    private Double noteEncadrant;

    @Size(max = 1000, message = "L'appréciation finale ne doit pas dépasser 1000 caractères")
    @Column(name = "appreciation_finale", length = 1000)
    private String appreciationFinale;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "date_soutenance")
    private LocalDate dateSoutenance;

    @Column(nullable = false)
    private boolean validee = false;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stage_id", unique = true, nullable = false)
    private Stage stage;

    public EvaluationStage() {
    }

    public EvaluationStage(Double noteEncadrant, String appreciationFinale, LocalDate dateSoutenance, boolean validee) {
        this.noteEncadrant = noteEncadrant;
        this.appreciationFinale = appreciationFinale;
        this.dateSoutenance = dateSoutenance;
        this.validee = validee;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getNoteEncadrant() {
        return noteEncadrant;
    }

    public void setNoteEncadrant(Double noteEncadrant) {
        this.noteEncadrant = noteEncadrant;
    }

    public String getAppreciationFinale() {
        return appreciationFinale;
    }

    public void setAppreciationFinale(String appreciationFinale) {
        this.appreciationFinale = appreciationFinale;
    }

    public LocalDate getDateSoutenance() {
        return dateSoutenance;
    }

    public void setDateSoutenance(LocalDate dateSoutenance) {
        this.dateSoutenance = dateSoutenance;
    }

    public boolean isValidee() {
        return validee;
    }

    public void setValidee(boolean validee) {
        this.validee = validee;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @Override
    public String toString() {
        return "EvaluationStage{id=" + id
                + ", noteEncadrant=" + noteEncadrant
                + ", dateSoutenance=" + dateSoutenance
                + ", validee=" + validee + '}';
    }
}
