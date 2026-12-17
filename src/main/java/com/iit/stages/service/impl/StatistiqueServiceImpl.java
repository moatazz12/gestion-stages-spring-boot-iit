package com.iit.stages.service.impl;

import com.iit.stages.repository.EnseignantRepository;
import com.iit.stages.repository.EntrepriseRepository;
import com.iit.stages.repository.EtudiantRepository;
import com.iit.stages.repository.StageRepository;
import com.iit.stages.service.IStatistiqueService;
import com.iit.stages.service.StatistiquesGlobales;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implémentation du service de statistiques globales des stages.
 */
@Service
@Transactional(readOnly = true)
public class StatistiqueServiceImpl implements IStatistiqueService {

    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;

    public StatistiqueServiceImpl(EtudiantRepository etudiantRepository,
                                  EnseignantRepository enseignantRepository,
                                  EntrepriseRepository entrepriseRepository,
                                  StageRepository stageRepository) {
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.stageRepository = stageRepository;
    }

    @Override
    public StatistiquesGlobales obtenirStatistiquesGlobales() {
        StatistiquesGlobales stats = new StatistiquesGlobales();
        stats.setTotalEtudiants(etudiantRepository.count());
        stats.setTotalEnseignants(enseignantRepository.count());
        stats.setTotalEntreprises(entrepriseRepository.count());
        stats.setTotalStages(stageRepository.count());
        stats.setStagesSansEncadrant(stageRepository.countByEnseignantIsNull());

        Double moyenne = stageRepository.calculerProgressionMoyenne();
        double moyenneArrondie = moyenne != null ? Math.round(moyenne * 10.0) / 10.0 : 0.0;
        stats.setProgressionMoyenne(moyenneArrondie);

        stats.setStagesParStatut(convertirEnMap(stageRepository.compterStagesParStatut()));
        stats.setStagesParEntreprise(convertirEnMap(stageRepository.compterStagesParEntreprise()));
        stats.setStagesParFiliere(convertirEnMap(stageRepository.compterStagesParFiliere()));

        return stats;
    }

    private Map<String, Long> convertirEnMap(List<Object[]> lignes) {
        Map<String, Long> resultat = new LinkedHashMap<>();
        if (lignes == null) {
            return resultat;
        }
        for (Object[] ligne : lignes) {
            if (ligne != null && ligne.length >= 2 && ligne[0] != null && ligne[1] != null) {
                String cle = ligne[0].toString();
                long valeur = ((Number) ligne[1]).longValue();
                resultat.put(cle, valeur);
            }
        }
        return resultat;
    }
}
