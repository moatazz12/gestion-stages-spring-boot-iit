package com.iit.stages.service;

import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutStage;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Interface du service métier de gestion des stages et des affectations.
 */
public interface IStageService {

    Page<Stage> listerPagines(String motCle, StatutStage statut, Long entrepriseId, Long enseignantId, Pageable pageable);

    List<Stage> listerTous();

    List<Stage> listerStagesSansEncadrant();

    Stage trouverParId(Long id);

    List<Stage> trouverParEtudiant(Long etudiantId);

    Stage trouverStageActifParEtudiantEmail(String etudiantEmail);

    Page<Stage> trouverParEnseignant(Long enseignantId, Pageable pageable);

    List<Stage> trouverParEnseignantEmail(String enseignantEmail);

    Stage creer(Stage stage);

    Stage modifier(Long id, Stage stage);

    void supprimer(Long id);

    Stage affecterEnseignant(Long stageId, Long enseignantId);

    Stage declarerAvancement(Long stageId, String etudiantEmail, int pourcentage, String commentaire);

    Stage changerStatut(Long stageId, StatutStage statut);
}
