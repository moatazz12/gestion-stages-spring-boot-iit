package com.iit.stages.dto.mapper;

import com.iit.stages.dto.EntrepriseRequestDTO;
import com.iit.stages.dto.EntrepriseResponseDTO;
import com.iit.stages.model.Entreprise;

/**
 * Mapper statique simple pour convertir l'entité {@link Entreprise} vers/depuis ses DTOs.
 */
public final class EntrepriseMapper {

    private EntrepriseMapper() {
    }

    public static Entreprise toEntity(EntrepriseRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Entreprise entreprise = new Entreprise();
        entreprise.setNom(dto.getNom());
        entreprise.setSecteur(dto.getSecteur());
        entreprise.setAdresse(dto.getAdresse());
        entreprise.setVille(dto.getVille());
        entreprise.setEmailContact(dto.getEmailContact());
        entreprise.setTelephone(dto.getTelephone());
        entreprise.setSiteWeb(dto.getSiteWeb());
        entreprise.setTuteurEntreprise(dto.getTuteurEntreprise());
        entreprise.setPartenaire(dto.isPartenaire());
        return entreprise;
    }

    public static EntrepriseResponseDTO toDTO(Entreprise entity) {
        if (entity == null) {
            return null;
        }
        EntrepriseResponseDTO dto = new EntrepriseResponseDTO();
        dto.setId(entity.getId());
        dto.setNom(entity.getNom());
        dto.setSecteur(entity.getSecteur());
        dto.setAdresse(entity.getAdresse());
        dto.setVille(entity.getVille());
        dto.setEmailContact(entity.getEmailContact());
        dto.setTelephone(entity.getTelephone());
        dto.setSiteWeb(entity.getSiteWeb());
        dto.setTuteurEntreprise(entity.getTuteurEntreprise());
        dto.setPartenaire(entity.isPartenaire());
        return dto;
    }
}
