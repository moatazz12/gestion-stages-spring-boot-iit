package com.iit.stages.dto.mapper;

import com.iit.stages.dto.EnseignantRequestDTO;
import com.iit.stages.dto.EnseignantResponseDTO;
import com.iit.stages.dto.EtudiantRequestDTO;
import com.iit.stages.dto.EtudiantResponseDTO;
import com.iit.stages.dto.PageResponseDTO;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Etudiant;
import java.util.List;
import org.springframework.data.domain.Page;

/**
 * Mapper statique simple pour convertir les entités Étudiant et Enseignant vers/depuis leurs DTOs.
 */
public final class UtilisateurMapper {

    private UtilisateurMapper() {
    }

    public static Etudiant toEtudiantEntity(EtudiantRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Etudiant etudiant = new Etudiant();
        etudiant.setNom(dto.getNom());
        etudiant.setPrenom(dto.getPrenom());
        etudiant.setEmail(dto.getEmail());
        etudiant.setMotDePasse(dto.getMotDePasse());
        etudiant.setTelephone(dto.getTelephone());
        etudiant.setNumeroCarte(dto.getNumeroCarte());
        etudiant.setFiliere(dto.getFiliere());
        etudiant.setNiveau(dto.getNiveau());
        etudiant.setPromotion(dto.getPromotion());
        return etudiant;
    }

    public static EtudiantResponseDTO toEtudiantDTO(Etudiant entity) {
        if (entity == null) {
            return null;
        }
        EtudiantResponseDTO dto = new EtudiantResponseDTO();
        dto.setId(entity.getId());
        dto.setNom(entity.getNom());
        dto.setPrenom(entity.getPrenom());
        dto.setEmail(entity.getEmail());
        dto.setTelephone(entity.getTelephone());
        dto.setActif(entity.isActif());
        dto.setNumeroCarte(entity.getNumeroCarte());
        dto.setFiliere(entity.getFiliere());
        dto.setNiveau(entity.getNiveau());
        dto.setPromotion(entity.getPromotion());
        return dto;
    }

    public static Enseignant toEnseignantEntity(EnseignantRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Enseignant enseignant = new Enseignant();
        enseignant.setNom(dto.getNom());
        enseignant.setPrenom(dto.getPrenom());
        enseignant.setEmail(dto.getEmail());
        enseignant.setMotDePasse(dto.getMotDePasse());
        enseignant.setTelephone(dto.getTelephone());
        enseignant.setMatricule(dto.getMatricule());
        enseignant.setSpecialite(dto.getSpecialite());
        enseignant.setGrade(dto.getGrade());
        enseignant.setCapaciteMaxEtudiants(dto.getCapaciteMaxEtudiants());
        return enseignant;
    }

    public static EnseignantResponseDTO toEnseignantDTO(Enseignant entity) {
        return toEnseignantDTO(entity, 0);
    }

    public static EnseignantResponseDTO toEnseignantDTO(Enseignant entity, int nombreStagesEncadres) {
        if (entity == null) {
            return null;
        }
        EnseignantResponseDTO dto = new EnseignantResponseDTO();
        dto.setId(entity.getId());
        dto.setNom(entity.getNom());
        dto.setPrenom(entity.getPrenom());
        dto.setEmail(entity.getEmail());
        dto.setTelephone(entity.getTelephone());
        dto.setActif(entity.isActif());
        dto.setMatricule(entity.getMatricule());
        dto.setSpecialite(entity.getSpecialite());
        dto.setGrade(entity.getGrade());
        dto.setCapaciteMaxEtudiants(entity.getCapaciteMaxEtudiants());
        dto.setNombreStagesEncadres(nombreStagesEncadres);
        return dto;
    }

    public static <R> PageResponseDTO<R> toPageResponse(Page<?> page, List<R> content) {
        return new PageResponseDTO<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
