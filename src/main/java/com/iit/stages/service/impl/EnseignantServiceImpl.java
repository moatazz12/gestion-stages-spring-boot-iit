package com.iit.stages.service.impl;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.DuplicateResourceException;
import com.iit.stages.exception.ResourceNotFoundException;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Role;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.repository.EnseignantRepository;
import com.iit.stages.repository.RoleRepository;
import com.iit.stages.repository.StageRepository;
import com.iit.stages.repository.UtilisateurRepository;
import com.iit.stages.service.IEnseignantService;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implémentation du service métier de gestion des enseignants encadrants.
 */
@Service
@Transactional
public class EnseignantServiceImpl implements IEnseignantService {

    private static final String ROLE_ENSEIGNANT = "ROLE_ENSEIGNANT";
    private static final List<StatutStage> STATUTS_ACTIFS = List.of(StatutStage.EN_ATTENTE, StatutStage.EN_COURS);

    private final EnseignantRepository enseignantRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final StageRepository stageRepository;
    private final PasswordEncoder passwordEncoder;

    public EnseignantServiceImpl(EnseignantRepository enseignantRepository,
                                 UtilisateurRepository utilisateurRepository,
                                 RoleRepository roleRepository,
                                 StageRepository stageRepository,
                                 PasswordEncoder passwordEncoder) {
        this.enseignantRepository = enseignantRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.roleRepository = roleRepository;
        this.stageRepository = stageRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Enseignant> listerPagines(String motCle, String specialite, Pageable pageable) {
        String filtreMotCle = motCle != null ? motCle.trim() : null;
        String filtreSpecialite = specialite != null ? specialite.trim() : null;
        return enseignantRepository.rechercher(filtreMotCle, filtreSpecialite, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Enseignant> listerTous() {
        return enseignantRepository.findAllByOrderByNomAscPrenomAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> listerSpecialites() {
        return enseignantRepository.findDistinctSpecialites();
    }

    @Override
    @Transactional(readOnly = true)
    public Enseignant trouverParId(Long id) {
        return enseignantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Enseignant trouverParEmail(String email) {
        return enseignantRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant introuvable pour l'email : " + email));
    }

    @Override
    public Enseignant creer(Enseignant enseignant) {
        if (utilisateurRepository.existsByEmailIgnoreCase(enseignant.getEmail())) {
            throw new DuplicateResourceException("Un compte existe déjà avec l'email : " + enseignant.getEmail());
        }
        if (enseignantRepository.existsByMatricule(enseignant.getMatricule())) {
            throw new DuplicateResourceException("Le matricule enseignant est déjà utilisé : " + enseignant.getMatricule());
        }
        if (enseignant.getMotDePasse() == null || enseignant.getMotDePasse().isBlank()) {
            throw new BusinessException("Le mot de passe de l'enseignant est obligatoire lors de la création");
        }

        enseignant.setMotDePasse(passwordEncoder.encode(enseignant.getMotDePasse()));
        Role role = roleRepository.findById(ROLE_ENSEIGNANT)
                .orElseGet(() -> roleRepository.save(new Role(ROLE_ENSEIGNANT, "Enseignant encadrant")));
        enseignant.ajouterRole(role);

        return enseignantRepository.save(enseignant);
    }

    @Override
    public Enseignant modifier(Long id, Enseignant donnees) {
        Enseignant existant = trouverParId(id);

        if (utilisateurRepository.existsByEmailIgnoreCaseAndIdNot(donnees.getEmail(), id)) {
            throw new DuplicateResourceException("Un autre compte utilise déjà l'email : " + donnees.getEmail());
        }
        if (enseignantRepository.existsByMatriculeAndIdNot(donnees.getMatricule(), id)) {
            throw new DuplicateResourceException("Un autre enseignant utilise déjà le matricule : " + donnees.getMatricule());
        }

        existant.setNom(donnees.getNom());
        existant.setPrenom(donnees.getPrenom());
        existant.setEmail(donnees.getEmail());
        existant.setTelephone(donnees.getTelephone());
        existant.setMatricule(donnees.getMatricule());
        existant.setSpecialite(donnees.getSpecialite());
        existant.setGrade(donnees.getGrade());
        existant.setCapaciteMaxEtudiants(donnees.getCapaciteMaxEtudiants());
        existant.setActif(donnees.isActif());

        if (donnees.getMotDePasse() != null && !donnees.getMotDePasse().isBlank()) {
            existant.setMotDePasse(passwordEncoder.encode(donnees.getMotDePasse()));
        }

        return enseignantRepository.save(existant);
    }

    @Override
    public void supprimer(Long id) {
        Enseignant existant = trouverParId(id);
        if (stageRepository.existsByEnseignantId(id)) {
            throw new BusinessException("Impossible de supprimer cet enseignant : des stages lui sont encore affectés");
        }
        enseignantRepository.delete(existant);
    }

    @Override
    @Transactional(readOnly = true)
    public long compterStagesActifs(Long enseignantId) {
        return stageRepository.countByEnseignantIdAndStatutIn(enseignantId, STATUTS_ACTIFS);
    }
}
