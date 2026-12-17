package com.iit.stages.service.impl;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.DuplicateResourceException;
import com.iit.stages.exception.ResourceNotFoundException;
import com.iit.stages.model.Etudiant;
import com.iit.stages.model.Role;
import com.iit.stages.repository.EtudiantRepository;
import com.iit.stages.repository.RoleRepository;
import com.iit.stages.repository.StageRepository;
import com.iit.stages.repository.UtilisateurRepository;
import com.iit.stages.service.IEtudiantService;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implémentation du service métier de gestion des étudiants stagiaires.
 */
@Service
@Transactional
public class EtudiantServiceImpl implements IEtudiantService {

    private static final String ROLE_ETUDIANT = "ROLE_ETUDIANT";

    private final EtudiantRepository etudiantRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final StageRepository stageRepository;
    private final PasswordEncoder passwordEncoder;

    public EtudiantServiceImpl(EtudiantRepository etudiantRepository,
                               UtilisateurRepository utilisateurRepository,
                               RoleRepository roleRepository,
                               StageRepository stageRepository,
                               PasswordEncoder passwordEncoder) {
        this.etudiantRepository = etudiantRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.roleRepository = roleRepository;
        this.stageRepository = stageRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Etudiant> listerPagines(String motCle, String filiere, Pageable pageable) {
        String filtreMotCle = motCle != null ? motCle.trim() : null;
        String filtreFiliere = filiere != null ? filiere.trim() : null;
        return etudiantRepository.rechercher(filtreMotCle, filtreFiliere, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Etudiant> listerTous() {
        return etudiantRepository.findAllByOrderByNomAscPrenomAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> listerFilieres() {
        return etudiantRepository.findDistinctFilieres();
    }

    @Override
    @Transactional(readOnly = true)
    public Etudiant trouverParId(Long id) {
        return etudiantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Etudiant trouverParEmail(String email) {
        return etudiantRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant introuvable pour l'email : " + email));
    }

    @Override
    public Etudiant creer(Etudiant etudiant) {
        if (utilisateurRepository.existsByEmailIgnoreCase(etudiant.getEmail())) {
            throw new DuplicateResourceException("Un compte existe déjà avec l'email : " + etudiant.getEmail());
        }
        if (etudiantRepository.existsByNumeroCarte(etudiant.getNumeroCarte())) {
            throw new DuplicateResourceException("Le numéro de carte est déjà utilisé : " + etudiant.getNumeroCarte());
        }
        if (etudiant.getMotDePasse() == null || etudiant.getMotDePasse().isBlank()) {
            throw new BusinessException("Le mot de passe de l'étudiant est obligatoire lors de la création");
        }

        etudiant.setMotDePasse(passwordEncoder.encode(etudiant.getMotDePasse()));
        Role role = roleRepository.findById(ROLE_ETUDIANT)
                .orElseGet(() -> roleRepository.save(new Role(ROLE_ETUDIANT, "Étudiant stagiaire")));
        etudiant.ajouterRole(role);

        return etudiantRepository.save(etudiant);
    }

    @Override
    public Etudiant modifier(Long id, Etudiant donnees) {
        Etudiant existant = trouverParId(id);

        if (utilisateurRepository.existsByEmailIgnoreCaseAndIdNot(donnees.getEmail(), id)) {
            throw new DuplicateResourceException("Un autre compte utilise déjà l'email : " + donnees.getEmail());
        }
        if (etudiantRepository.existsByNumeroCarteAndIdNot(donnees.getNumeroCarte(), id)) {
            throw new DuplicateResourceException("Un autre étudiant utilise déjà la carte : " + donnees.getNumeroCarte());
        }

        existant.setNom(donnees.getNom());
        existant.setPrenom(donnees.getPrenom());
        existant.setEmail(donnees.getEmail());
        existant.setTelephone(donnees.getTelephone());
        existant.setNumeroCarte(donnees.getNumeroCarte());
        existant.setFiliere(donnees.getFiliere());
        existant.setNiveau(donnees.getNiveau());
        existant.setPromotion(donnees.getPromotion());
        existant.setActif(donnees.isActif());

        if (donnees.getMotDePasse() != null && !donnees.getMotDePasse().isBlank()) {
            existant.setMotDePasse(passwordEncoder.encode(donnees.getMotDePasse()));
        }

        return etudiantRepository.save(existant);
    }

    @Override
    public void supprimer(Long id) {
        Etudiant existant = trouverParId(id);
        if (stageRepository.existsByEtudiantId(id)) {
            throw new BusinessException("Impossible de supprimer cet étudiant : un ou plusieurs stages lui sont associés");
        }
        etudiantRepository.delete(existant);
    }
}
