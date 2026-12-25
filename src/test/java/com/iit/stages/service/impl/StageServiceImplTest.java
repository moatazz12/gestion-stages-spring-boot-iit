package com.iit.stages.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.UnauthorizedActionException;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Entreprise;
import com.iit.stages.model.Etudiant;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.repository.EnseignantRepository;
import com.iit.stages.repository.EntrepriseRepository;
import com.iit.stages.repository.EtudiantRepository;
import com.iit.stages.repository.StageRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests unitaires JUnit 5 + Mockito pour {@link StageServiceImpl}.
 */
@ExtendWith(MockitoExtension.class)
class StageServiceImplTest {

    @Mock
    private StageRepository stageRepository;

    @Mock
    private EtudiantRepository etudiantRepository;

    @Mock
    private EnseignantRepository enseignantRepository;

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @InjectMocks
    private StageServiceImpl stageService;

    private Etudiant etudiant;
    private Enseignant enseignant;
    private Entreprise entreprise;

    @BeforeEach
    void setUp() {
        etudiant = new Etudiant(
                "Triki", "Moataz", "moataz.triki@iit.tn", "pwd",
                "55100200", "IIT-2026-001", "Génie Logiciel", "3ème année", "2026-2027");
        etudiant.setId(1L);

        enseignant = new Enseignant(
                "Zayeni", "Mohamed", "mohamed.zayani@iit.tn", "pwd",
                "74111222", "ENS-01", "Spring Boot", "Professeur", 2);
        enseignant.setId(2L);

        entreprise = new Entreprise(
                "Vermeg", "FinTech", "Lac 2", "Tunis", "rh@vermeg.com", "71111222", "Karim");
        entreprise.setId(3L);
    }

    @Test
    void testCreerStageGenereCinqEtapesStandard() {
        Stage nouveau = new Stage(
                "Plateforme Stages", "Description", "Spring Boot",
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 6, 30), etudiant, entreprise);

        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(etudiant));
        when(entrepriseRepository.findById(3L)).thenReturn(Optional.of(entreprise));
        when(stageRepository.save(any(Stage.class))).thenAnswer(inv -> inv.getArgument(0));

        Stage resultat = stageService.creer(nouveau);

        assertEquals(5, resultat.getEtapes().size());
        assertEquals(1, resultat.getEtapes().get(0).getOrdre());
        assertEquals(5, resultat.getEtapes().get(4).getOrdre());
        assertEquals(StatutStage.EN_ATTENTE, resultat.getStatut());
    }

    @Test
    void testCreerStageRejetteDateFinAvantDateDebut() {
        Stage invalide = new Stage(
                "Stage Invalide", "Description", "Java",
                LocalDate.of(2026, 6, 1), LocalDate.of(2026, 2, 1), etudiant, entreprise);

        assertThrows(BusinessException.class, () -> stageService.creer(invalide));
    }

    @Test
    void testAffecterEnseignantOkEtCapaciteMaxAtteinte() {
        Stage stage = new Stage(
                "Stage Test", "Description", "Java",
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 6, 30), etudiant, entreprise);
        stage.setId(10L);

        when(stageRepository.findById(10L)).thenReturn(Optional.of(stage));
        when(enseignantRepository.findById(2L)).thenReturn(Optional.of(enseignant));
        when(stageRepository.countByEnseignantIdAndStatutIn(eq(2L), anyCollection())).thenReturn(1L);
        when(stageRepository.save(any(Stage.class))).thenAnswer(inv -> inv.getArgument(0));

        Stage affecte = stageService.affecterEnseignant(10L, 2L);
        assertEquals(enseignant, affecte.getEnseignant());
        assertEquals(StatutStage.EN_COURS, affecte.getStatut());

        stage.setEnseignant(null);
        when(stageRepository.countByEnseignantIdAndStatutIn(eq(2L), anyCollection())).thenReturn(2L);
        assertThrows(BusinessException.class, () -> stageService.affecterEnseignant(10L, 2L));

        stage.setStatut(StatutStage.TERMINE);
        assertThrows(BusinessException.class, () -> stageService.affecterEnseignant(10L, 2L));
    }

    @Test
    void testDeclarerAvancementControlesEtSucces() {
        Stage stage = new Stage(
                "Stage Avancement", "Description", "Java",
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 6, 30), etudiant, entreprise);
        stage.setId(15L);

        when(stageRepository.findById(15L)).thenReturn(Optional.of(stage));

        assertThrows(BusinessException.class,
                () -> stageService.declarerAvancement(15L, "moataz.triki@iit.tn", 65, "Sans encadrant"));

        stage.setEnseignant(enseignant);
        when(stageRepository.save(any(Stage.class))).thenAnswer(inv -> inv.getArgument(0));

        Stage maj = stageService.declarerAvancement(15L, "moataz.triki@iit.tn", 65, "Module REST terminé");
        assertEquals(65, maj.getPourcentageAvancement());
        assertEquals("Module REST terminé", maj.getDerniereDeclarationAvancement());
        assertNotNull(maj.getDateDernierAvancement());
        assertEquals(StatutStage.EN_COURS, maj.getStatut());

        assertThrows(UnauthorizedActionException.class,
                () -> stageService.declarerAvancement(15L, "autre@iit.tn", 70, "Piratage"));
        assertThrows(BusinessException.class,
                () -> stageService.declarerAvancement(15L, "moataz.triki@iit.tn", 120, "Trop grand"));
    }
}
