package com.iit.stages.service.impl;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.ResourceNotFoundException;
import com.iit.stages.exception.UnauthorizedActionException;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.EvaluationStage;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Observation;
import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutEtape;
import com.iit.stages.model.enums.StatutReunion;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.repository.EnseignantRepository;
import com.iit.stages.repository.EtapeProgressionRepository;
import com.iit.stages.repository.EvaluationStageRepository;
import com.iit.stages.repository.LivrableRepository;
import com.iit.stages.repository.ObservationRepository;
import com.iit.stages.repository.ReunionSuiviRepository;
import com.iit.stages.repository.StageRepository;
import com.iit.stages.service.ISuiviStageService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implémentation du service de suivi pédagogique des stages.
 */
@Service
@Transactional
public class SuiviStageServiceImpl implements ISuiviStageService {

    private final StageRepository stageRepository;
    private final EtapeProgressionRepository etapeRepository;
    private final ReunionSuiviRepository reunionRepository;
    private final ObservationRepository observationRepository;
    private final LivrableRepository livrableRepository;
    private final EvaluationStageRepository evaluationRepository;
    private final EnseignantRepository enseignantRepository;

    public SuiviStageServiceImpl(StageRepository stageRepository,
                                 EtapeProgressionRepository etapeRepository,
                                 ReunionSuiviRepository reunionRepository,
                                 ObservationRepository observationRepository,
                                 LivrableRepository livrableRepository,
                                 EvaluationStageRepository evaluationRepository,
                                 EnseignantRepository enseignantRepository) {
        this.stageRepository = stageRepository;
        this.etapeRepository = etapeRepository;
        this.reunionRepository = reunionRepository;
        this.observationRepository = observationRepository;
        this.livrableRepository = livrableRepository;
        this.evaluationRepository = evaluationRepository;
        this.enseignantRepository = enseignantRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EtapeProgression> listerEtapes(Long stageId) {
        verifierStageExiste(stageId);
        return etapeRepository.findByStageIdOrderByOrdreAsc(stageId);
    }

    @Override
    public EtapeProgression soumettreEtape(Long etapeId, String etudiantEmail) {
        EtapeProgression etape = etapeRepository.findById(etapeId)
                .orElseThrow(() -> new ResourceNotFoundException("Étape", etapeId));
        Stage stage = etape.getStage();

        if (stage.getEtudiant() == null || !stage.getEtudiant().getEmail().equalsIgnoreCase(etudiantEmail)) {
            throw new UnauthorizedActionException("Vous ne pouvez soumettre que les étapes de votre propre stage");
        }
        if (stage.getEnseignant() == null) {
            throw new BusinessException("Aucun enseignant encadrant n'est encore affecté à ce stage. Veuillez attendre l'affectation par l'administration.");
        }
        if (livrableRepository.findByStageIdOrderByDateDepotDesc(stage.getId()).isEmpty()) {
            throw new BusinessException("Veuillez déposer au moins un livrable avant de soumettre cette étape pour validation.");
        }
        if (etape.getOrdre() > 1) {
            List<EtapeProgression> toutes = etapeRepository.findByStageIdOrderByOrdreAsc(stage.getId());
            for (EtapeProgression candidate : toutes) {
                if (candidate.getOrdre() == etape.getOrdre() - 1
                        && candidate.getStatut() != StatutEtape.SOUMISE
                        && candidate.getStatut() != StatutEtape.VALIDEE) {
                    throw new BusinessException("Veuillez d'abord soumettre ou faire valider l'étape précédente.");
                }
            }
        }
        if (etape.getStatut() == StatutEtape.VALIDEE) {
            throw new BusinessException("Cette étape a déjà été validée par l'encadrant");
        }

        etape.setStatut(StatutEtape.SOUMISE);
        if (stage.getStatut() == StatutStage.EN_ATTENTE) {
            stage.setStatut(StatutStage.EN_COURS);
            stageRepository.save(stage);
        }

        return etapeRepository.save(etape);
    }

    @Override
    public EtapeProgression validerEtape(Long etapeId, String enseignantEmail, StatutEtape statut, String commentaire) {
        if (statut != StatutEtape.VALIDEE && statut != StatutEtape.A_REVOIR) {
            throw new BusinessException("Le statut de validation d'une étape doit être VALIDEE ou A_REVOIR");
        }

        EtapeProgression etape = etapeRepository.findById(etapeId)
                .orElseThrow(() -> new ResourceNotFoundException("Étape", etapeId));
        Stage stage = etape.getStage();

        if (stage.getEnseignant() == null || !stage.getEnseignant().getEmail().equalsIgnoreCase(enseignantEmail)) {
            throw new UnauthorizedActionException("Seul l'enseignant encadrant affecté à ce stage peut valider cette étape");
        }

        etape.setStatut(statut);
        etape.setCommentaireValidation(commentaire);
        if (statut == StatutEtape.VALIDEE) {
            etape.setDateValidation(LocalDateTime.now());
        } else {
            etape.setDateValidation(null);
        }
        EtapeProgression enregistree = etapeRepository.save(etape);

        long totalEtapes = etapeRepository.countByStageId(stage.getId());
        if (totalEtapes > 0) {
            long etapesValidees = etapeRepository.countByStageIdAndStatut(stage.getId(), StatutEtape.VALIDEE);
            int pourcentage = (int) Math.round((etapesValidees * 100.0) / totalEtapes);
            stage.setPourcentageAvancement(pourcentage);

            if (pourcentage == 100) {
                stage.setStatut(StatutStage.TERMINE);
            } else if (stage.getStatut() == StatutStage.EN_ATTENTE || stage.getStatut() == StatutStage.TERMINE) {
                stage.setStatut(StatutStage.EN_COURS);
            }
            stageRepository.save(stage);
        }

        return enregistree;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReunionSuivi> listerReunions(Long stageId) {
        verifierStageExiste(stageId);
        return reunionRepository.findByStageIdOrderByDateReunionDesc(stageId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReunionSuivi> listerProchainesReunionsEnseignant(String enseignantEmail) {
        Enseignant enseignant = enseignantRepository.findByEmailIgnoreCase(enseignantEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant introuvable : " + enseignantEmail));
        List<ReunionSuivi> reunions = reunionRepository.findByStageEnseignantIdAndStatutOrderByDateReunionAsc(
                enseignant.getId(), StatutReunion.PLANIFIEE);
        for (ReunionSuivi reunion : reunions) {
            if (reunion.getStage() != null) {
                reunion.getStage().getTitre();
                if (reunion.getStage().getEtudiant() != null) {
                    reunion.getStage().getEtudiant().getNom();
                }
            }
        }
        return reunions;
    }

    @Override
    public ReunionSuivi creerReunion(Long stageId, ReunionSuivi reunion) {
        Stage stage = trouverStage(stageId);
        reunion.setId(null);
        if (reunion.getDateReunion() != null && reunion.getDateReunion().isBefore(LocalDateTime.now().minusMinutes(5))) {
            throw new BusinessException("La date de la réunion doit être aujourd'hui ou dans le futur.");
        }
        if (reunion.getStatut() == null) {
            reunion.setStatut(StatutReunion.PLANIFIEE);
        }
        reunion.setStage(stage);
        return reunionRepository.save(reunion);
    }

    @Override
    public ReunionSuivi modifierReunion(Long reunionId, ReunionSuivi donnees) {
        ReunionSuivi existante = reunionRepository.findById(reunionId)
                .orElseThrow(() -> new ResourceNotFoundException("Réunion de suivi", reunionId));

        existante.setDateReunion(donnees.getDateReunion());
        existante.setSujet(donnees.getSujet());
        existante.setLieuOuLien(donnees.getLieuOuLien());
        existante.setCompteRendu(donnees.getCompteRendu());
        if (donnees.getStatut() != null) {
            existante.setStatut(donnees.getStatut());
        }

        return reunionRepository.save(existante);
    }

    @Override
    public void supprimerReunion(Long reunionId) {
        ReunionSuivi existante = reunionRepository.findById(reunionId)
                .orElseThrow(() -> new ResourceNotFoundException("Réunion de suivi", reunionId));
        reunionRepository.delete(existante);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Observation> listerObservations(Long stageId) {
        verifierStageExiste(stageId);
        List<Observation> observations = observationRepository.findByStageIdOrderByDateCreationDesc(stageId);
        for (Observation obs : observations) {
            if (obs.getAuteur() != null) {
                obs.getAuteur().getNom();
            }
        }
        return observations;
    }

    @Override
    public Observation ajouterObservation(Long stageId, String enseignantEmail, Observation observation) {
        Stage stage = trouverStage(stageId);
        Enseignant auteur = enseignantRepository.findByEmailIgnoreCase(enseignantEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant introuvable : " + enseignantEmail));

        observation.setId(null);
        observation.setStage(stage);
        observation.setAuteur(auteur);
        return observationRepository.save(observation);
    }

    @Override
    public void supprimerObservation(Long observationId) {
        Observation existante = observationRepository.findById(observationId)
                .orElseThrow(() -> new ResourceNotFoundException("Observation", observationId));
        observationRepository.delete(existante);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Livrable> listerLivrables(Long stageId) {
        verifierStageExiste(stageId);
        return livrableRepository.findByStageIdOrderByDateDepotDesc(stageId);
    }

    @Override
    public Livrable deposerLivrable(Long stageId, String etudiantEmail, Livrable livrable) {
        Stage stage = trouverStage(stageId);
        if (stage.getEtudiant() == null || !stage.getEtudiant().getEmail().equalsIgnoreCase(etudiantEmail)) {
            throw new UnauthorizedActionException("Vous ne pouvez déposer des livrables que sur votre propre stage");
        }
        livrable.setId(null);
        livrable.setStage(stage);
        return livrableRepository.save(livrable);
    }

    @Override
    public void supprimerLivrable(Long livrableId, String etudiantEmail) {
        supprimerLivrable(livrableId, etudiantEmail, false);
    }

    @Override
    public void supprimerLivrable(Long livrableId, String demandeurEmail, boolean estAdmin) {
        Livrable existant = livrableRepository.findById(livrableId)
                .orElseThrow(() -> new ResourceNotFoundException("Livrable", livrableId));

        if (!estAdmin) {
            Stage stage = existant.getStage();
            if (stage.getEtudiant() == null || !stage.getEtudiant().getEmail().equalsIgnoreCase(demandeurEmail)) {
                throw new UnauthorizedActionException("Vous ne pouvez supprimer que vos propres livrables");
            }
        }
        livrableRepository.delete(existant);
    }

    @Override
    public EvaluationStage enregistrerEvaluation(Long stageId, EvaluationStage donnees) {
        if (donnees.getNoteEncadrant() != null
                && (donnees.getNoteEncadrant() < 0.0 || donnees.getNoteEncadrant() > 20.0)) {
            throw new BusinessException("La note de l'encadrant doit être comprise entre 0 et 20");
        }
        if (donnees.getDateSoutenance() != null && donnees.getDateSoutenance().isBefore(LocalDate.now().plusDays(7))) {
            throw new BusinessException("La date de soutenance doit être planifiée au minimum 7 jours après aujourd'hui.");
        }

        Stage stage = trouverStage(stageId);
        EvaluationStage evaluation = evaluationRepository.findByStageId(stageId).orElseGet(EvaluationStage::new);
        evaluation.setNoteEncadrant(donnees.getNoteEncadrant());
        evaluation.setAppreciationFinale(donnees.getAppreciationFinale());
        evaluation.setDateSoutenance(donnees.getDateSoutenance());
        evaluation.setValidee(donnees.isValidee());
        evaluation.setStage(stage);

        EvaluationStage enregistree = evaluationRepository.save(evaluation);
        stage.setEvaluation(enregistree);
        if (enregistree.isValidee() && stage.getStatut() != StatutStage.ANNULE) {
            stage.setStatut(StatutStage.TERMINE);
            stageRepository.save(stage);
        }
        return enregistree;
    }

    private Stage trouverStage(Long stageId) {
        return stageRepository.findById(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", stageId));
    }

    private void verifierStageExiste(Long stageId) {
        if (!stageRepository.existsById(stageId)) {
            throw new ResourceNotFoundException("Stage", stageId);
        }
    }
}
