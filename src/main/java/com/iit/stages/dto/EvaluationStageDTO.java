package com.iit.stages.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * DTO représentant l'évaluation finale d'un stage (relation 1-1).
 */
public class EvaluationStageDTO {

    private Long id;

    @DecimalMin(value = "0.0", message = "La note minimale est 0")
    @DecimalMax(value = "20.0", message = "La note maximale est 20")
    private Double noteEncadrant;

    @Size(max = 1000, message = "L'appréciation finale ne doit pas dépasser 1000 caractères")
    private String appreciationFinale;

    private LocalDate dateSoutenance;
    private boolean validee;
    private Long stageId;

    public EvaluationStageDTO() {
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

    public Long getStageId() {
        return stageId;
    }

    public void setStageId(Long stageId) {
        this.stageId = stageId;
    }
}
