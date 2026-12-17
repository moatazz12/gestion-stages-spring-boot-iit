package com.iit.stages.service.impl;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.DuplicateResourceException;
import com.iit.stages.exception.ResourceNotFoundException;
import com.iit.stages.model.Entreprise;
import com.iit.stages.repository.EntrepriseRepository;
import com.iit.stages.repository.StageRepository;
import com.iit.stages.service.IEntrepriseService;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implémentation du service métier de gestion des entreprises d'accueil.
 */
@Service
@Transactional
public class EntrepriseServiceImpl implements IEntrepriseService {

    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;

    public EntrepriseServiceImpl(EntrepriseRepository entrepriseRepository,
                                 StageRepository stageRepository) {
        this.entrepriseRepository = entrepriseRepository;
        this.stageRepository = stageRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Entreprise> listerPagines(String motCle, String ville, Pageable pageable) {
        String filtreMotCle = motCle != null ? motCle.trim() : null;
        String filtreVille = ville != null ? ville.trim() : null;
        return entrepriseRepository.rechercher(filtreMotCle, filtreVille, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Entreprise> listerToutes() {
        return entrepriseRepository.findAllByOrderByNomAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> listerVilles() {
        return entrepriseRepository.findDistinctVilles();
    }

    @Override
    @Transactional(readOnly = true)
    public Entreprise trouverParId(Long id) {
        return entrepriseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", id));
    }

    @Override
    public Entreprise creer(Entreprise entreprise) {
        if (entrepriseRepository.existsByNomIgnoreCase(entreprise.getNom())) {
            throw new DuplicateResourceException("Une entreprise portant le nom '" + entreprise.getNom() + "' existe déjà");
        }
        return entrepriseRepository.save(entreprise);
    }

    @Override
    public Entreprise modifier(Long id, Entreprise donnees) {
        Entreprise existante = trouverParId(id);
        if (entrepriseRepository.existsByNomIgnoreCaseAndIdNot(donnees.getNom(), id)) {
            throw new DuplicateResourceException("Une autre entreprise porte déjà le nom : " + donnees.getNom());
        }

        existante.setNom(donnees.getNom());
        existante.setSecteur(donnees.getSecteur());
        existante.setAdresse(donnees.getAdresse());
        existante.setVille(donnees.getVille());
        existante.setEmailContact(donnees.getEmailContact());
        existante.setTelephone(donnees.getTelephone());
        existante.setSiteWeb(donnees.getSiteWeb());
        existante.setTuteurEntreprise(donnees.getTuteurEntreprise());
        existante.setPartenaire(donnees.isPartenaire());

        return entrepriseRepository.save(existante);
    }

    @Override
    public void supprimer(Long id) {
        Entreprise existante = trouverParId(id);
        if (stageRepository.existsByEntrepriseId(id)) {
            throw new BusinessException("Impossible de supprimer cette entreprise : des stages y sont rattachés");
        }
        entrepriseRepository.delete(existante);
    }
}
