package com.iit.stages.dto.mapper;

import com.iit.stages.dto.EtapeProgressionDTO;
import com.iit.stages.dto.EvaluationStageDTO;
import com.iit.stages.dto.LivrableDTO;
import com.iit.stages.dto.ObservationDTO;
import com.iit.stages.dto.ReunionSuiviDTO;
import com.iit.stages.dto.StatistiquesGlobalesDTO;
import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.EvaluationStage;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Observation;
import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.service.StatistiquesGlobales;

/**
 * Mapper statique simple pour les entités de suivi de stage et les statistiques.
 */
public final class SuiviMapper {

    private SuiviMapper() {
    }

    public static EtapeProgressionDTO toEtapeDTO(EtapeProgression entity) {
        if (entity == null) {
            return null;
        }
        EtapeProgressionDTO dto = new EtapeProgressionDTO();
        dto.setId(entity.getId());
        dto.setOrdre(entity.getOrdre());
        dto.setTitre(entity.getTitre());
        dto.setDescription(entity.getDescription());
        dto.setDateEcheance(entity.getDateEcheance());
        dto.setDateValidation(entity.getDateValidation());
        dto.setStatut(entity.getStatut());
        dto.setCommentaireValidation(entity.getCommentaireValidation());
        dto.setStageId(entity.getStage() != null ? entity.getStage().getId() : null);
        return dto;
    }

    public static ReunionSuiviDTO toReunionDTO(ReunionSuivi entity) {
        if (entity == null) {
            return null;
        }
        ReunionSuiviDTO dto = new ReunionSuiviDTO();
        dto.setId(entity.getId());
        dto.setDateReunion(entity.getDateReunion());
        dto.setSujet(entity.getSujet());
        dto.setLieuOuLien(entity.getLieuOuLien());
        dto.setCompteRendu(entity.getCompteRendu());
        dto.setStatut(entity.getStatut());
        dto.setStageId(entity.getStage() != null ? entity.getStage().getId() : null);
        return dto;
    }

    public static ReunionSuivi toReunionEntity(ReunionSuiviDTO dto) {
        if (dto == null) {
            return null;
        }
        ReunionSuivi reunion = new ReunionSuivi();
        reunion.setDateReunion(dto.getDateReunion());
        reunion.setSujet(dto.getSujet());
        reunion.setLieuOuLien(dto.getLieuOuLien());
        reunion.setCompteRendu(dto.getCompteRendu());
        if (dto.getStatut() != null) {
            reunion.setStatut(dto.getStatut());
        }
        return reunion;
    }

    public static ObservationDTO toObservationDTO(Observation entity) {
        if (entity == null) {
            return null;
        }
        ObservationDTO dto = new ObservationDTO();
        dto.setId(entity.getId());
        dto.setContenu(entity.getContenu());
        dto.setRecommandation(entity.getRecommandation());
        dto.setDateCreation(entity.getDateCreation());
        dto.setImportante(entity.isImportante());
        dto.setStageId(entity.getStage() != null ? entity.getStage().getId() : null);
        if (entity.getAuteur() != null) {
            dto.setAuteurId(entity.getAuteur().getId());
            dto.setAuteurNomComplet(entity.getAuteur().getNomComplet().trim());
        }
        return dto;
    }

    public static Observation toObservationEntity(ObservationDTO dto) {
        if (dto == null) {
            return null;
        }
        Observation observation = new Observation();
        observation.setContenu(dto.getContenu());
        observation.setRecommandation(dto.getRecommandation());
        observation.setImportante(dto.isImportante());
        return observation;
    }

    public static LivrableDTO toLivrableDTO(Livrable entity) {
        if (entity == null) {
            return null;
        }
        LivrableDTO dto = new LivrableDTO();
        dto.setId(entity.getId());
        dto.setTitre(entity.getTitre());
        dto.setDescription(entity.getDescription());
        dto.setUrlLien(entity.getUrlLien());
        dto.setType(entity.getType());
        dto.setDateDepot(entity.getDateDepot());
        dto.setVersion(entity.getVersion());
        dto.setNomFichier(entity.getNomFichier());
        dto.setStageId(entity.getStage() != null ? entity.getStage().getId() : null);
        return dto;
    }

    public static Livrable toLivrableEntity(LivrableDTO dto) {
        if (dto == null) {
            return null;
        }
        Livrable livrable = new Livrable();
        livrable.setTitre(dto.getTitre());
        livrable.setDescription(dto.getDescription());
        livrable.setUrlLien(dto.getUrlLien());
        livrable.setType(dto.getType());
        livrable.setVersion(dto.getVersion());
        return livrable;
    }

    public static EvaluationStageDTO toEvaluationDTO(EvaluationStage entity) {
        if (entity == null) {
            return null;
        }
        EvaluationStageDTO dto = new EvaluationStageDTO();
        dto.setId(entity.getId());
        dto.setNoteEncadrant(entity.getNoteEncadrant());
        dto.setAppreciationFinale(entity.getAppreciationFinale());
        dto.setDateSoutenance(entity.getDateSoutenance());
        dto.setValidee(entity.isValidee());
        dto.setStageId(entity.getStage() != null ? entity.getStage().getId() : null);
        return dto;
    }

    public static EvaluationStage toEvaluationEntity(EvaluationStageDTO dto) {
        if (dto == null) {
            return null;
        }
        EvaluationStage evaluation = new EvaluationStage();
        evaluation.setNoteEncadrant(dto.getNoteEncadrant());
        evaluation.setAppreciationFinale(dto.getAppreciationFinale());
        evaluation.setDateSoutenance(dto.getDateSoutenance());
        evaluation.setValidee(dto.isValidee());
        return evaluation;
    }

    public static StatistiquesGlobalesDTO toStatistiquesDTO(StatistiquesGlobales stats) {
        if (stats == null) {
            return null;
        }
        StatistiquesGlobalesDTO dto = new StatistiquesGlobalesDTO();
        dto.setTotalEtudiants(stats.getTotalEtudiants());
        dto.setTotalEnseignants(stats.getTotalEnseignants());
        dto.setTotalEntreprises(stats.getTotalEntreprises());
        dto.setTotalStages(stats.getTotalStages());
        dto.setStagesSansEncadrant(stats.getStagesSansEncadrant());
        dto.setProgressionMoyenne(stats.getProgressionMoyenne());
        dto.setStagesParStatut(stats.getStagesParStatut());
        dto.setStagesParEntreprise(stats.getStagesParEntreprise());
        dto.setStagesParFiliere(stats.getStagesParFiliere());
        return dto;
    }
}
