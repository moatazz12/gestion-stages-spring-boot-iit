package com.iit.stages.service.impl;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.ResourceNotFoundException;
import com.iit.stages.exception.UnauthorizedActionException;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Entreprise;
import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.Etudiant;
import com.iit.stages.model.Observation;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.repository.EnseignantRepository;
import com.iit.stages.repository.EntrepriseRepository;
import com.iit.stages.repository.EtudiantRepository;
import com.iit.stages.repository.StageRepository;
import com.iit.stages.service.IStageService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implémentation du service métier central de gestion des stages.
 */
@Service
@Transactional
public class StageServiceImpl implements IStageService {

    private static final List<StatutStage> STATUTS_ACTIFS = List.of(StatutStage.EN_ATTENTE, StatutStage.EN_COURS);

    private static final String[] TITRES_ETAPES_STANDARD = {
            "Cahier des charges",
            "Conception et modélisation UML",
            "Réalisation et développement",
            "Rédaction du rapport final",
            "Préparation et soutenance"
    };

    private static final String[] DESCRIPTIONS_ETAPES_STANDARD = {
            "Définition du périmètre, besoins fonctionnels et planning prévisionnel",
            "Architecture applicative, diagrammes UML et modèle de données",
            "Implémentation des modules, intégration et jeux de tests",
            "Rédaction complète du mémoire technique et relecture encadrant",
            "Support de présentation et démonstration finale"
    };

    private final StageRepository stageRepository;
    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final EntrepriseRepository entrepriseRepository;

    public StageServiceImpl(StageRepository stageRepository,
                            EtudiantRepository etudiantRepository,
                            EnseignantRepository enseignantRepository,
                            EntrepriseRepository entrepriseRepository) {
        this.stageRepository = stageRepository;
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.entrepriseRepository = entrepriseRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Stage> listerPagines(String motCle, StatutStage statut, Long entrepriseId, Long enseignantId,
                                     Pageable pageable) {
        String filtreMotCle = motCle != null ? motCle.trim() : null;
        Page<Stage> page = stageRepository.rechercher(filtreMotCle, statut, entrepriseId, enseignantId, pageable);
        for (Stage stage : page.getContent()) {
            initialiserResumeStage(stage);
        }
        return page;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stage> listerTous() {
        List<Stage> stages = stageRepository.findAll();
        for (Stage stage : stages) {
            initialiserResumeStage(stage);
        }
        return stages;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stage> listerStagesSansEncadrant() {
        List<Stage> stages = stageRepository.findByEnseignantIsNull();
        for (Stage stage : stages) {
            initialiserResumeStage(stage);
        }
        return stages;
    }

    @Override
    @Transactional(readOnly = true)
    public Stage trouverParId(Long id) {
        Stage stage = stageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", id));
        initialiserDetailsStage(stage);
        return stage;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stage> trouverParEtudiant(Long etudiantId) {
        List<Stage> stages = stageRepository.findByEtudiantIdOrderByDateDebutDesc(etudiantId);
        for (Stage stage : stages) {
            initialiserDetailsStage(stage);
        }
        return stages;
    }

    @Override
    @Transactional(readOnly = true)
    public Stage trouverStageActifParEtudiantEmail(String etudiantEmail) {
        Etudiant etudiant = etudiantRepository.findByEmailIgnoreCase(etudiantEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant introuvable : " + etudiantEmail));
        List<Stage> stages = stageRepository.findByEtudiantIdOrderByDateDebutDesc(etudiant.getId());
        if (stages.isEmpty()) {
            throw new ResourceNotFoundException("Aucun stage trouvé pour l'étudiant : " + etudiantEmail);
        }
        Stage actif = stages.get(0);
        initialiserDetailsStage(actif);
        return actif;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Stage> trouverParEnseignant(Long enseignantId, Pageable pageable) {
        Page<Stage> page = stageRepository.findByEnseignantIdOrderByDateDebutDesc(enseignantId, pageable);
        for (Stage stage : page.getContent()) {
            initialiserResumeStage(stage);
        }
        return page;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stage> trouverParEnseignantEmail(String enseignantEmail) {
        Enseignant enseignant = enseignantRepository.findByEmailIgnoreCase(enseignantEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant introuvable : " + enseignantEmail));
        List<Stage> stages = stageRepository.findByEnseignantIdOrderByDateDebutDesc(enseignant.getId());
        for (Stage stage : stages) {
            initialiserResumeStage(stage);
        }
        return stages;
    }

    @Override
    public Stage creer(Stage stage) {
        validerDatesStage(stage.getDateDebut(), stage.getDateFin());

        if (stage.getEtudiant() == null || stage.getEtudiant().getId() == null) {
            throw new BusinessException("Un étudiant doit être sélectionné pour créer un stage");
        }
        if (stage.getEntreprise() == null || stage.getEntreprise().getId() == null) {
            throw new BusinessException("Une entreprise d'accueil doit être sélectionnée pour créer un stage");
        }

        Etudiant etudiant = etudiantRepository.findById(stage.getEtudiant().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant", stage.getEtudiant().getId()));
        Entreprise entreprise = entrepriseRepository.findById(stage.getEntreprise().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", stage.getEntreprise().getId()));

        stage.setEtudiant(etudiant);
        stage.setEntreprise(entreprise);

        if (stage.getEnseignant() != null && stage.getEnseignant().getId() != null) {
            Enseignant enseignant = enseignantRepository.findById(stage.getEnseignant().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Enseignant", stage.getEnseignant().getId()));
            verifierCapaciteEnseignant(enseignant);
            stage.setEnseignant(enseignant);
            if (stage.getStatut() == null || stage.getStatut() == StatutStage.EN_ATTENTE) {
                stage.setStatut(StatutStage.EN_COURS);
            }
        } else {
            stage.setEnseignant(null);
            if (stage.getStatut() == null) {
                stage.setStatut(StatutStage.EN_ATTENTE);
            }
        }

        if (stage.getEtapes().isEmpty()) {
            genererEtapesStandard(stage);
        }

        Stage enregistre = stageRepository.save(stage);
        initialiserDetailsStage(enregistre);
        return enregistre;
    }

    @Override
    public Stage modifier(Long id, Stage donnees) {
        Stage existant = trouverParId(id);
        validerDatesStage(donnees.getDateDebut(), donnees.getDateFin());

        existant.setTitre(donnees.getTitre());
        existant.setDescription(donnees.getDescription());
        existant.setTechnologies(donnees.getTechnologies());
        existant.setDateDebut(donnees.getDateDebut());
        existant.setDateFin(donnees.getDateFin());
        if (donnees.getStatut() != null) {
            existant.setStatut(donnees.getStatut());
        }

        if (donnees.getEtudiant() != null && donnees.getEtudiant().getId() != null) {
            Etudiant etudiant = etudiantRepository.findById(donnees.getEtudiant().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Étudiant", donnees.getEtudiant().getId()));
            existant.setEtudiant(etudiant);
        }

        if (donnees.getEntreprise() != null && donnees.getEntreprise().getId() != null) {
            Entreprise entreprise = entrepriseRepository.findById(donnees.getEntreprise().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Entreprise", donnees.getEntreprise().getId()));
            existant.setEntreprise(entreprise);
        }

        if (donnees.getEnseignant() != null && donnees.getEnseignant().getId() != null) {
            Long nouvelId = donnees.getEnseignant().getId();
            boolean changementEncadrant = existant.getEnseignant() == null
                    || !existant.getEnseignant().getId().equals(nouvelId);
            if (changementEncadrant) {
                Enseignant enseignant = enseignantRepository.findById(nouvelId)
                        .orElseThrow(() -> new ResourceNotFoundException("Enseignant", nouvelId));
                verifierCapaciteEnseignant(enseignant);
                existant.setEnseignant(enseignant);
            }
        }

        Stage enregistre = stageRepository.save(existant);
        initialiserDetailsStage(enregistre);
        return enregistre;
    }

    @Override
    public void supprimer(Long id) {
        Stage existant = stageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", id));
        stageRepository.delete(existant);
    }

    @Override
    public Stage affecterEnseignant(Long stageId, Long enseignantId) {
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", stageId));
        if (stage.getStatut() == StatutStage.TERMINE || stage.getStatut() == StatutStage.ANNULE) {
            throw new BusinessException("Impossible de modifier l'affectation d'un stage terminé ou annulé.");
        }
        Enseignant enseignant = enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", enseignantId));

        if (stage.getEnseignant() == null || !stage.getEnseignant().getId().equals(enseignantId)) {
            verifierCapaciteEnseignant(enseignant);
        }

        stage.setEnseignant(enseignant);
        if (stage.getStatut() == StatutStage.EN_ATTENTE) {
            stage.setStatut(StatutStage.EN_COURS);
        }

        Stage enregistre = stageRepository.save(stage);
        initialiserDetailsStage(enregistre);
        return enregistre;
    }

    @Override
    public Stage declarerAvancement(Long stageId, String etudiantEmail, int pourcentage, String commentaire) {
        if (pourcentage < 0 || pourcentage > 100) {
            throw new BusinessException("Le pourcentage d'avancement doit être compris entre 0 et 100");
        }

        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", stageId));

        if (stage.getEtudiant() == null || !stage.getEtudiant().getEmail().equalsIgnoreCase(etudiantEmail)) {
            throw new UnauthorizedActionException("Vous ne pouvez déclarer l'avancement que pour votre propre stage");
        }
        if (stage.getEnseignant() == null) {
            throw new BusinessException("Aucun enseignant encadrant n'est encore affecté à ce stage. Veuillez attendre l'affectation par l'administration.");
        }

        stage.setPourcentageAvancement(pourcentage);
        stage.setDerniereDeclarationAvancement(commentaire);
        stage.setDateDernierAvancement(LocalDateTime.now());
        if (pourcentage > 0 && stage.getStatut() == StatutStage.EN_ATTENTE) {
            stage.setStatut(StatutStage.EN_COURS);
        }

        Stage enregistre = stageRepository.save(stage);
        initialiserDetailsStage(enregistre);
        return enregistre;
    }

    @Override
    public Stage changerStatut(Long stageId, StatutStage statut) {
        if (statut == null) {
            throw new BusinessException("Le statut du stage est obligatoire");
        }
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", stageId));
        stage.setStatut(statut);
        Stage enregistre = stageRepository.save(stage);
        initialiserDetailsStage(enregistre);
        return enregistre;
    }

    private void validerDatesStage(LocalDate dateDebut, LocalDate dateFin) {
        if (dateDebut == null || dateFin == null) {
            throw new BusinessException("Les dates de début et de fin du stage sont obligatoires");
        }
        if (dateFin.isBefore(dateDebut)) {
            throw new BusinessException("La date de fin du stage ne peut pas être antérieure à la date de début");
        }
    }

    private void verifierCapaciteEnseignant(Enseignant enseignant) {
        long stagesActifs = stageRepository.countByEnseignantIdAndStatutIn(enseignant.getId(), STATUTS_ACTIFS);
        if (stagesActifs >= enseignant.getCapaciteMaxEtudiants()) {
            throw new BusinessException(
                    "Capacité maximale atteinte pour l'enseignant " + enseignant.getNomComplet()
                            + " (" + enseignant.getCapaciteMaxEtudiants() + " stagiaires maximum)");
        }
    }

    private void genererEtapesStandard(Stage stage) {
        long totalJours = Math.max(5L, ChronoUnit.DAYS.between(stage.getDateDebut(), stage.getDateFin()));
        for (int i = 0; i < TITRES_ETAPES_STANDARD.length; i++) {
            long decalageJours = Math.round(((i + 1) * (double) totalJours) / TITRES_ETAPES_STANDARD.length);
            LocalDate echeance = stage.getDateDebut().plusDays(decalageJours);
            if (echeance.isAfter(stage.getDateFin())) {
                echeance = stage.getDateFin();
            }
            EtapeProgression etape = new EtapeProgression(
                    i + 1,
                    TITRES_ETAPES_STANDARD[i],
                    DESCRIPTIONS_ETAPES_STANDARD[i],
                    echeance);
            stage.ajouterEtape(etape);
        }
    }

    private void initialiserResumeStage(Stage stage) {
        if (stage.getEtudiant() != null) {
            stage.getEtudiant().getNom();
        }
        if (stage.getEntreprise() != null) {
            stage.getEntreprise().getNom();
        }
        if (stage.getEnseignant() != null) {
            stage.getEnseignant().getNom();
        }
    }

    private void initialiserDetailsStage(Stage stage) {
        initialiserResumeStage(stage);
        stage.getEtapes().size();
        stage.getReunions().size();
        for (Observation obs : stage.getObservations()) {
            if (obs.getAuteur() != null) {
                obs.getAuteur().getNom();
            }
        }
        stage.getLivrables().size();
        if (stage.getEvaluation() != null) {
            stage.getEvaluation().getNoteEncadrant();
        }
    }
}
