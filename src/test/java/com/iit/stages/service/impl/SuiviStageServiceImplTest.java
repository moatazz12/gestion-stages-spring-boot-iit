package com.iit.stages.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.UnauthorizedActionException;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Entreprise;
import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.Etudiant;
import com.iit.stages.model.EvaluationStage;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutEtape;
import com.iit.stages.model.enums.StatutReunion;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.model.enums.TypeLivrable;
import com.iit.stages.repository.EnseignantRepository;
import com.iit.stages.repository.EtapeProgressionRepository;
import com.iit.stages.repository.EvaluationStageRepository;
import com.iit.stages.repository.LivrableRepository;
import com.iit.stages.repository.ObservationRepository;
import com.iit.stages.repository.ReunionSuiviRepository;
import com.iit.stages.repository.StageRepository;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests unitaires JUnit 5 + Mockito pour {@link SuiviStageServiceImpl}.
 */
@ExtendWith(MockitoExtension.class)
class SuiviStageServiceImplTest {

    @Mock
    private StageRepository stageRepository;

    @Mock
    private EtapeProgressionRepository etapeRepository;

    @Mock
    private ReunionSuiviRepository reunionRepository;

    @Mock
    private ObservationRepository observationRepository;

    @Mock
    private LivrableRepository livrableRepository;

    @Mock
    private EvaluationStageRepository evaluationRepository;

    @Mock
    private EnseignantRepository enseignantRepository;

    @InjectMocks
    private SuiviStageServiceImpl suiviStageService;

    private Etudiant etudiant;
    private Enseignant enseignant;
    private Stage stage;
    private EtapeProgression etape;

    @BeforeEach
    void setUp() {
        etudiant = new Etudiant(
                "Triki", "Moataz", "moataz.triki@iit.tn", "pwd",
                "55100200", "IIT-2026-001", "Génie Logiciel", "3ème année", "2026-2027");
        etudiant.setId(1L);

        enseignant = new Enseignant(
                "Zayeni", "Mohamed", "mohamed.zayani@iit.tn", "pwd",
                "74111222", "ENS-01", "Spring Boot", "Professeur", 10);
        enseignant.setId(2L);

        Entreprise entreprise = new Entreprise(
                "Vermeg", "FinTech", "Lac 2", "Tunis", "rh@vermeg.com", "71111222", "Karim");
        entreprise.setId(3L);

        stage = new Stage(
                "Plateforme Stages", "Description", "Spring Boot",
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 6, 30), etudiant, entreprise);
        stage.setId(10L);
        stage.setEnseignant(enseignant);
        stage.setStatut(StatutStage.EN_COURS);

        etape = new EtapeProgression(1, "Cahier des charges", "Analyse", LocalDate.of(2026, 2, 20));
        etape.setId(100L);
        etape.setStage(stage);
    }

    @Test
    void testValiderEtapeRecalculePourcentageEtTermineStage() {
        etape.setStatut(StatutEtape.SOUMISE);
        when(etapeRepository.findById(100L)).thenReturn(Optional.of(etape));
        when(etapeRepository.save(any(EtapeProgression.class))).thenAnswer(inv -> inv.getArgument(0));
        when(stageRepository.save(any(Stage.class))).thenAnswer(inv -> inv.getArgument(0));

        when(etapeRepository.countByStageId(10L)).thenReturn(5L);
        when(etapeRepository.countByStageIdAndStatut(10L, StatutEtape.VALIDEE)).thenReturn(2L);

        EtapeProgression validee = suiviStageService.validerEtape(
                100L, "mohamed.zayani@iit.tn", StatutEtape.VALIDEE, "Bien rédigé");
        assertEquals(StatutEtape.VALIDEE, validee.getStatut());
        assertNotNull(validee.getDateValidation());
        assertEquals(40, stage.getPourcentageAvancement());
        assertEquals(StatutStage.EN_COURS, stage.getStatut());

        etape.setStatut(StatutEtape.SOUMISE);
        when(etapeRepository.countByStageIdAndStatut(10L, StatutEtape.VALIDEE)).thenReturn(5L);
        suiviStageService.validerEtape(100L, "mohamed.zayani@iit.tn", StatutEtape.VALIDEE, "Finalisé");
        assertEquals(100, stage.getPourcentageAvancement());
        assertEquals(StatutStage.TERMINE, stage.getStatut());
    }

    @Test
    void testValiderEtapeNonSoumiseRejete() {
        etape.setStatut(StatutEtape.A_FAIRE);
        when(etapeRepository.findById(100L)).thenReturn(Optional.of(etape));

        assertThrows(BusinessException.class,
                () -> suiviStageService.validerEtape(
                        100L, "mohamed.zayani@iit.tn", StatutEtape.VALIDEE, "Impossible"));
    }

    @Test
    void testEvaluationBloqueeAvant100Pourcent() {
        when(stageRepository.findById(10L)).thenReturn(Optional.of(stage));
        when(etapeRepository.countByStageId(10L)).thenReturn(5L);
        when(etapeRepository.countByStageIdAndStatut(10L, StatutEtape.VALIDEE)).thenReturn(4L);

        EvaluationStage evaluation = new EvaluationStage(17.0, "Trop tôt", LocalDate.now().plusDays(10), true);
        assertThrows(BusinessException.class,
                () -> suiviStageService.enregistrerEvaluation(10L, evaluation));
    }

    @Test
    void testReunionTermineeOuAnnuleeNeRedevientPasPlanifiee() {
        ReunionSuivi realisee = new ReunionSuivi();
        realisee.setId(50L);
        realisee.setStatut(StatutReunion.REALISEE);
        ReunionSuivi maj = new ReunionSuivi();
        maj.setStatut(StatutReunion.PLANIFIEE);

        when(reunionRepository.findById(50L)).thenReturn(Optional.of(realisee));
        assertThrows(BusinessException.class, () -> suiviStageService.modifierReunion(50L, maj));

        realisee.setStatut(StatutReunion.ANNULEE);
        assertThrows(BusinessException.class, () -> suiviStageService.modifierReunion(50L, maj));
    }

    @Test
    void testValiderEtapeParAutreEnseignantRejete() {
        when(etapeRepository.findById(100L)).thenReturn(Optional.of(etape));

        assertThrows(UnauthorizedActionException.class,
                () -> suiviStageService.validerEtape(
                        100L, "autre.prof@iit.tn", StatutEtape.VALIDEE, "Non autorisé"));
    }

    @Test
    void testSoumettreEtapeEtDeposerLivrableOwnership() {
        when(etapeRepository.findById(100L)).thenReturn(Optional.of(etape));
        when(etapeRepository.save(any(EtapeProgression.class))).thenAnswer(inv -> inv.getArgument(0));

        stage.setEnseignant(null);
        assertThrows(BusinessException.class,
                () -> suiviStageService.soumettreEtape(100L, "moataz.triki@iit.tn"));
        stage.setEnseignant(enseignant);

        // Sans livrable déposé : refusé
        when(livrableRepository.findByStageIdOrderByDateDepotDesc(10L)).thenReturn(Collections.emptyList());
        assertThrows(BusinessException.class,
                () -> suiviStageService.soumettreEtape(100L, "moataz.triki@iit.tn"));

        // Avec un livrable de mauvais type (RAPPORT_INTERMEDIAIRE au lieu de CAHIER_DES_CHARGES) : refusé
        Livrable mauvaisType = new Livrable(
                "Rapport intermédiaire", "PDF", "https://drive.exemple/rapport",
                TypeLivrable.RAPPORT_INTERMEDIAIRE, "v1");
        when(livrableRepository.findByStageIdOrderByDateDepotDesc(10L)).thenReturn(List.of(mauvaisType));
        assertThrows(BusinessException.class,
                () -> suiviStageService.soumettreEtape(100L, "moataz.triki@iit.tn"));

        // Avec un livrable correspondant à l'étape 1 (CAHIER_DES_CHARGES) : autorisé
        Livrable livrable = new Livrable(
                "Cahier des charges", "PDF", "https://drive.exemple/cdc",
                TypeLivrable.CAHIER_DES_CHARGES, "v1");
        when(livrableRepository.findByStageIdOrderByDateDepotDesc(10L)).thenReturn(List.of(livrable));

        // Étape 2 avant soumission de l'étape 1 (même avec livrable de type RAPPORT_INTERMEDIAIRE) : refusé
        EtapeProgression etape2 = new EtapeProgression(2, "Conception", "UML", LocalDate.of(2026, 3, 20));
        etape2.setId(101L);
        etape2.setStage(stage);
        when(livrableRepository.findByStageIdOrderByDateDepotDesc(10L)).thenReturn(List.of(livrable, mauvaisType));
        when(etapeRepository.findById(101L)).thenReturn(Optional.of(etape2));
        when(etapeRepository.findByStageIdOrderByOrdreAsc(10L)).thenReturn(List.of(etape, etape2));
        assertThrows(BusinessException.class,
                () -> suiviStageService.soumettreEtape(101L, "moataz.triki@iit.tn"));

        EtapeProgression soumise = suiviStageService.soumettreEtape(100L, "moataz.triki@iit.tn");
        assertEquals(StatutEtape.SOUMISE, soumise.getStatut());

        assertThrows(UnauthorizedActionException.class,
                () -> suiviStageService.soumettreEtape(100L, "intrus@iit.tn"));

        when(stageRepository.findById(10L)).thenReturn(Optional.of(stage));
        when(livrableRepository.save(any(Livrable.class))).thenAnswer(inv -> inv.getArgument(0));

        Livrable depose = suiviStageService.deposerLivrable(10L, "moataz.triki@iit.tn", livrable);
        assertEquals(stage, depose.getStage());

        assertThrows(UnauthorizedActionException.class,
                () -> suiviStageService.deposerLivrable(10L, "intrus@iit.tn", livrable));
    }
}
