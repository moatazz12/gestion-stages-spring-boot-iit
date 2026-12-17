package com.iit.stages.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Entreprise;
import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.Etudiant;
import com.iit.stages.model.EvaluationStage;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Observation;
import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutEtape;
import com.iit.stages.model.enums.StatutReunion;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.model.enums.TypeLivrable;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Tests de persistance {@code @DataJpaTest} pour {@link Stage}, ses relations 1-1 / 1-N,
 * ses requêtes JPQL multi-critères et ses agrégations statistiques.
 */
@DataJpaTest
@ActiveProfiles("test")
class StageRepositoryTest {

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private EntrepriseRepository entrepriseRepository;

    @Autowired
    private StageRepository stageRepository;

    @Autowired
    private EvaluationStageRepository evaluationStageRepository;

    @Autowired
    private EtapeProgressionRepository etapeProgressionRepository;

    @Autowired
    private ReunionSuiviRepository reunionSuiviRepository;

    @Autowired
    private ObservationRepository observationRepository;

    @Autowired
    private LivrableRepository livrableRepository;

    @Autowired
    private EntityManager entityManager;

    private Enseignant encadrant;
    private Entreprise entreprise1;
    private Entreprise entreprise2;
    private Stage stageAffecte;
    private Stage stageSansEncadrant;

    @BeforeEach
    void setUp() {
        encadrant = enseignantRepository.save(new Enseignant(
                "Zayeni", "Mohamed", "mohamed.zayani@iit.tn", "$2a$10$pwd",
                "22111222", "ENS-100", "Spring Boot", "Professeur", 10));

        Etudiant etu1 = etudiantRepository.save(new Etudiant(
                "Triki", "Moataz", "moataz.triki@iit.tn", "$2a$10$pwd1",
                "55111222", "CARTE-101", "Génie Logiciel", "3ème année", "2026-2027"));

        Etudiant etu2 = etudiantRepository.save(new Etudiant(
                "Abida", "Yassin", "yassin.abida@iit.tn", "$2a$10$pwd2",
                "55444555", "CARTE-102", "Data Science", "3ème année", "2026-2027"));

        entreprise1 = entrepriseRepository.save(new Entreprise(
                "Vermeg", "FinTech", "Lac 2", "Tunis", "rh@vermeg.com", "71000111", "Sami Tuteur"));
        entreprise2 = entrepriseRepository.save(new Entreprise(
                "Telnet", "Ingénierie", "Technopole", "Sfax", "contact@telnet.tn", "74000222", "Amine Tuteur"));

        stageAffecte = new Stage(
                "Plateforme Spring Boot PFE", "Conception et réalisation", "Java 21, Spring Boot, MySQL",
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 6, 30), etu1, entreprise1);
        stageAffecte.setEnseignant(encadrant);
        stageAffecte.setStatut(StatutStage.EN_COURS);
        stageAffecte.setPourcentageAvancement(60);

        EtapeProgression etape1 = new EtapeProgression(1, "Cahier des charges", "Analyse", LocalDate.of(2026, 2, 20));
        etape1.setStatut(StatutEtape.VALIDEE);
        EtapeProgression etape2 = new EtapeProgression(2, "Conception UML", "Diagrammes", LocalDate.of(2026, 3, 15));
        etape2.setStatut(StatutEtape.SOUMISE);
        stageAffecte.ajouterEtape(etape1);
        stageAffecte.ajouterEtape(etape2);

        ReunionSuivi reunion = new ReunionSuivi(
                LocalDateTime.of(2026, 3, 10, 10, 0), "Point avancement S1", "Salle B12", "Validation architecture");
        reunion.setStatut(StatutReunion.REALISEE);
        stageAffecte.ajouterReunion(reunion);

        Observation obs = new Observation("Bon avancement global", "Compléter les tests", true, encadrant);
        stageAffecte.ajouterObservation(obs);

        Livrable livrable = new Livrable(
                "Dépôt GitHub PFE", "Code backend initial", "https://github.com/exemple/pfe", TypeLivrable.CODE_SOURCE, "v1.0");
        stageAffecte.ajouterLivrable(livrable);

        EvaluationStage evaluation = new EvaluationStage(
                18.5, "Excellent travail d'ingénierie", LocalDate.of(2026, 6, 28), true);
        stageAffecte.definirEvaluation(evaluation);

        stageAffecte = stageRepository.save(stageAffecte);

        stageSansEncadrant = new Stage(
                "Pipeline Data Analytics", "Traitement de données", "Python, Spark",
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 7, 15), etu2, entreprise2);
        stageSansEncadrant.setStatut(StatutStage.EN_ATTENTE);
        stageSansEncadrant.setPourcentageAvancement(20);
        stageSansEncadrant = stageRepository.save(stageSansEncadrant);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void testRelations11Et1NetRequetesSuivi() {
        EvaluationStage eval = evaluationStageRepository.findByStageId(stageAffecte.getId()).orElseThrow();
        assertEquals(18.5, eval.getNoteEncadrant());
        assertTrue(eval.isValidee());

        List<EtapeProgression> etapes = etapeProgressionRepository.findByStageIdOrderByOrdreAsc(stageAffecte.getId());
        assertEquals(2, etapes.size());
        assertEquals(1, etapes.get(0).getOrdre());
        assertEquals(1, etapeProgressionRepository.countByStageIdAndStatut(stageAffecte.getId(), StatutEtape.VALIDEE));

        assertEquals(1, reunionSuiviRepository.findByStageIdOrderByDateReunionDesc(stageAffecte.getId()).size());
        assertEquals(1, observationRepository.countByStageIdAndImportanteTrue(stageAffecte.getId()));
        assertEquals(1, livrableRepository.countByStageId(stageAffecte.getId()));
    }

    @Test
    void testRechercheMultiCriteresIncluantStagesSansEncadrant() {
        Page<Stage> tous = stageRepository.rechercher(null, null, null, null, PageRequest.of(0, 10));
        assertEquals(2, tous.getTotalElements());

        Page<Stage> filtresParMotCle = stageRepository.rechercher("Spring", null, null, null, PageRequest.of(0, 10));
        assertEquals(1, filtresParMotCle.getTotalElements());
        assertEquals(stageAffecte.getId(), filtresParMotCle.getContent().get(0).getId());

        Page<Stage> filtresParEntreprise = stageRepository.rechercher("", StatutStage.EN_ATTENTE, entreprise2.getId(), null, PageRequest.of(0, 10));
        assertEquals(1, filtresParEntreprise.getTotalElements());
        assertEquals(stageSansEncadrant.getId(), filtresParEntreprise.getContent().get(0).getId());

        assertEquals(1, stageRepository.countByEnseignantIsNull());
        assertEquals(1, stageRepository.countByEnseignantIdAndStatutIn(
                encadrant.getId(), List.of(StatutStage.EN_ATTENTE, StatutStage.EN_COURS)));
    }

    @Test
    void testAgregationStatistiquesJpql() {
        Double moyenne = stageRepository.calculerProgressionMoyenne();
        assertNotNull(moyenne);
        assertEquals(40.0, moyenne, 0.01);

        assertEquals(2, stageRepository.compterStagesParStatut().size());
        assertEquals(2, stageRepository.compterStagesParEntreprise().size());
        assertEquals(2, stageRepository.compterStagesParFiliere().size());
    }

    @Test
    void testCascadeSuppressionStage() {
        Long stageId = stageAffecte.getId();
        Stage recharge = stageRepository.findById(stageId).orElseThrow();

        stageRepository.delete(recharge);
        entityManager.flush();
        entityManager.clear();

        assertFalse(stageRepository.existsById(stageId));
        assertFalse(evaluationStageRepository.existsByStageId(stageId));
        assertEquals(0, etapeProgressionRepository.countByStageId(stageId));
        assertTrue(reunionSuiviRepository.findByStageIdOrderByDateReunionDesc(stageId).isEmpty());
        assertTrue(observationRepository.findByStageIdOrderByDateCreationDesc(stageId).isEmpty());
        assertEquals(0, livrableRepository.countByStageId(stageId));
    }
}
