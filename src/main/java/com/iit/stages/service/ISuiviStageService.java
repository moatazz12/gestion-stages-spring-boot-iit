package com.iit.stages.service;

import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.EvaluationStage;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Observation;
import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.model.enums.StatutEtape;
import com.iit.stages.model.enums.TypeLivrable;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

/**
 * Interface du service métier dédié au suivi pédagogique d'un stage
 * (étapes, réunions, observations, livrables et évaluation finale).
 */
public interface ISuiviStageService {

    List<EtapeProgression> listerEtapes(Long stageId);

    EtapeProgression soumettreEtape(Long etapeId, String etudiantEmail);

    EtapeProgression validerEtape(Long etapeId, String enseignantEmail, StatutEtape statut, String commentaire);

    List<ReunionSuivi> listerReunions(Long stageId);

    List<ReunionSuivi> listerProchainesReunionsEnseignant(String enseignantEmail);

    ReunionSuivi creerReunion(Long stageId, ReunionSuivi reunion);

    ReunionSuivi modifierReunion(Long reunionId, ReunionSuivi reunion);

    void supprimerReunion(Long reunionId);

    List<Observation> listerObservations(Long stageId);

    Observation ajouterObservation(Long stageId, String enseignantEmail, Observation observation);

    void supprimerObservation(Long observationId);

    List<Livrable> listerLivrables(Long stageId);

    Livrable deposerLivrable(Long stageId, String etudiantEmail, Livrable livrable);

    Livrable deposerLivrableAvecFichier(Long stageId,
                                        String etudiantEmail,
                                        String titre,
                                        TypeLivrable type,
                                        String version,
                                        String description,
                                        MultipartFile fichier);

    Livrable trouverLivrableParId(Long livrableId);

    byte[] lireFichierLivrable(Long livrableId);

    void supprimerLivrable(Long livrableId, String etudiantEmail);

    void supprimerLivrable(Long livrableId, String demandeurEmail, boolean estAdmin);

    EvaluationStage enregistrerEvaluation(Long stageId, EvaluationStage evaluation);
}
