package com.iit.stages.dto.mapper;

import com.iit.stages.dto.StageRequestDTO;
import com.iit.stages.dto.StageResponseDTO;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Entreprise;
import com.iit.stages.model.Etudiant;
import com.iit.stages.model.Stage;

/**
 * Mapper statique simple pour convertir l'entité {@link Stage} vers/depuis ses DTOs.
 */
public final class StageMapper {

    private StageMapper() {
    }

    public static Stage toEntity(StageRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Stage stage = new Stage();
        stage.setTitre(dto.getTitre());
        stage.setDescription(dto.getDescription());
        stage.setTechnologies(dto.getTechnologies());
        stage.setDateDebut(dto.getDateDebut());
        stage.setDateFin(dto.getDateFin());
        if (dto.getStatut() != null) {
            stage.setStatut(dto.getStatut());
        }

        if (dto.getEtudiantId() != null) {
            Etudiant etudiant = new Etudiant();
            etudiant.setId(dto.getEtudiantId());
            stage.setEtudiant(etudiant);
        }
        if (dto.getEntrepriseId() != null) {
            Entreprise entreprise = new Entreprise();
            entreprise.setId(dto.getEntrepriseId());
            stage.setEntreprise(entreprise);
        }
        if (dto.getEnseignantId() != null) {
            Enseignant enseignant = new Enseignant();
            enseignant.setId(dto.getEnseignantId());
            stage.setEnseignant(enseignant);
        }
        return stage;
    }

    public static StageResponseDTO toDTO(Stage entity) {
        if (entity == null) {
            return null;
        }
        StageResponseDTO dto = new StageResponseDTO();
        dto.setId(entity.getId());
        dto.setTitre(entity.getTitre());
        dto.setDescription(entity.getDescription());
        dto.setTechnologies(entity.getTechnologies());
        dto.setDateDebut(entity.getDateDebut());
        dto.setDateFin(entity.getDateFin());
        dto.setStatut(entity.getStatut());
        dto.setPourcentageAvancement(entity.getPourcentageAvancement());
        dto.setDerniereDeclarationAvancement(entity.getDerniereDeclarationAvancement());
        dto.setDateDernierAvancement(entity.getDateDernierAvancement());

        if (entity.getEtudiant() != null) {
            dto.setEtudiantId(entity.getEtudiant().getId());
            dto.setEtudiantNomComplet(entity.getEtudiant().getNomComplet().trim());
            dto.setEtudiantNumeroCarte(entity.getEtudiant().getNumeroCarte());
            dto.setEtudiantFiliere(entity.getEtudiant().getFiliere());
        }
        if (entity.getEnseignant() != null) {
            dto.setEnseignantId(entity.getEnseignant().getId());
            dto.setEnseignantNomComplet(entity.getEnseignant().getNomComplet().trim());
        }
        if (entity.getEntreprise() != null) {
            dto.setEntrepriseId(entity.getEntreprise().getId());
            dto.setEntrepriseNom(entity.getEntreprise().getNom());
        }
        return dto;
    }
}
