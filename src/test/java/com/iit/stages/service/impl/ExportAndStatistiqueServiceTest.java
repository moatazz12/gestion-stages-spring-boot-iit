package com.iit.stages.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Entreprise;
import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.Etudiant;
import com.iit.stages.model.EvaluationStage;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Observation;
import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.model.enums.TypeLivrable;
import com.iit.stages.repository.EnseignantRepository;
import com.iit.stages.repository.EntrepriseRepository;
import com.iit.stages.repository.EtudiantRepository;
import com.iit.stages.repository.StageRepository;
import com.iit.stages.service.StatistiquesGlobales;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests unitaires JUnit 5 + Mockito pour {@link StatistiqueServiceImpl} et {@link ExportServiceImpl}.
 */
@ExtendWith(MockitoExtension.class)
class ExportAndStatistiqueServiceTest {

    @Mock
    private EtudiantRepository etudiantRepository;

    @Mock
    private EnseignantRepository enseignantRepository;

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @Mock
    private StageRepository stageRepository;

    @InjectMocks
    private StatistiqueServiceImpl statistiqueService;

    @InjectMocks
    private ExportServiceImpl exportService;

    @Test
    void testObtenirStatistiquesGlobales() {
        when(etudiantRepository.count()).thenReturn(15L);
        when(enseignantRepository.count()).thenReturn(4L);
        when(entrepriseRepository.count()).thenReturn(8L);
        when(stageRepository.count()).thenReturn(12L);
        when(stageRepository.countByEnseignantIsNull()).thenReturn(2L);
        when(stageRepository.calculerProgressionMoyenne()).thenReturn(62.345);
        when(stageRepository.compterStagesParStatut()).thenReturn(List.<Object[]>of(
                new Object[]{StatutStage.EN_COURS, 8L},
                new Object[]{StatutStage.TERMINE, 4L}));
        when(stageRepository.compterStagesParEntreprise()).thenReturn(List.<Object[]>of(
                new Object[]{"Vermeg", 5L}));
        when(stageRepository.compterStagesParFiliere()).thenReturn(List.<Object[]>of(
                new Object[]{"Génie Logiciel", 10L}));

        StatistiquesGlobales stats = statistiqueService.obtenirStatistiquesGlobales();

        assertEquals(15L, stats.getTotalEtudiants());
        assertEquals(4L, stats.getTotalEnseignants());
        assertEquals(8L, stats.getTotalEntreprises());
        assertEquals(12L, stats.getTotalStages());
        assertEquals(2L, stats.getStagesSansEncadrant());
        assertEquals(62.3, stats.getProgressionMoyenne());
        assertEquals(8L, stats.getStagesParStatut().get("EN_COURS"));
        assertEquals(5L, stats.getStagesParEntreprise().get("Vermeg"));
        assertEquals(10L, stats.getStagesParFiliere().get("Génie Logiciel"));
    }

    @Test
    void testExporterStagesCsvEtPdf() {
        Etudiant etudiant = new Etudiant(
                "Triki", "Moataz", "moataz.triki@iit.tn", "pwd",
                "55100200", "IIT-2026-001", "Génie Logiciel", "3ème année", "2026-2027");
        Enseignant enseignant = new Enseignant(
                "Zayeni", "Mohamed", "mohamed.zayani@iit.tn", "pwd",
                "74111222", "ENS-01", "Spring Boot", "Professeur", 10);
        Entreprise entreprise = new Entreprise(
                "Vermeg", "FinTech", "Lac 2", "Tunis", "rh@vermeg.com", "71111222", "Karim");

        Stage stage = new Stage(
                "Plateforme Stages IIT", "Description", "Spring Boot, Docker",
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 6, 30), etudiant, entreprise);
        stage.setId(42L);
        stage.setEnseignant(enseignant);
        stage.setStatut(StatutStage.EN_COURS);
        stage.setPourcentageAvancement(80);
        stage.setDerniereDeclarationAvancement("Module Docker presque terminé.");
        stage.setDateDernierAvancement(LocalDateTime.of(2026, 5, 10, 14, 30));
        stage.ajouterEtape(new EtapeProgression(1, "Cahier des charges", "Analyse", LocalDate.of(2026, 2, 20)));
        stage.ajouterLivrable(new Livrable("CDC v1", "Spécifications", "https://github.com/exemple/cdc",
                TypeLivrable.CAHIER_DES_CHARGES, "v1"));
        stage.ajouterReunion(new ReunionSuivi(LocalDateTime.of(2026, 5, 12, 10, 0),
                "Point Docker", "Salle B12", "Validation Dockerfile"));
        stage.ajouterObservation(new Observation("Attention à la sécurité JWT", "Externaliser la clé secrète",
                true, enseignant));
        stage.definirEvaluation(new EvaluationStage(18.0, "Très bien", LocalDate.of(2026, 6, 29), true));

        byte[] csvBytes = exportService.exporterStagesCsv(List.of(stage));
        String csv = new String(csvBytes, StandardCharsets.UTF_8);
        assertTrue(csv.contains("Numero Carte"));
        assertTrue(csv.contains("Etapes Validees"));
        assertTrue(csv.contains("Note (/20)"));
        assertTrue(csv.contains("En cours"));
        assertTrue(csv.contains("Plateforme Stages IIT"));
        assertTrue(csv.contains("Vermeg"));
        assertTrue(csv.contains(",80"));
        assertTrue(csv.contains("18.0"));

        when(stageRepository.findById(42L)).thenReturn(Optional.of(stage));
        byte[] pdfBytes = exportService.exporterFicheStagePdf(42L);
        assertTrue(pdfBytes.length > 2000);
        String headerPdf = new String(pdfBytes, 0, 4, StandardCharsets.US_ASCII);
        assertEquals("%PDF", headerPdf);
        assertEquals("fiche-stage-42-Moataz_Triki.pdf", exportService.genererNomFichierPdf(42L));

        byte[] xlsxBytes = exportService.exporterStagesExcel(List.of(stage));
        assertTrue(xlsxBytes.length > 2000);
        assertEquals("PK", new String(xlsxBytes, 0, 2, StandardCharsets.US_ASCII));
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(xlsxBytes))) {
            Sheet sheet = wb.getSheet("Stages IIT");
            assertEquals("ID", sheet.getRow(0).getCell(0).getStringCellValue());
            Row row1 = sheet.getRow(1);
            assertEquals("Plateforme Stages IIT", row1.getCell(1).getStringCellValue());
            assertEquals("Moataz Triki", row1.getCell(3).getStringCellValue());
            assertEquals(80.0, row1.getCell(15).getNumericCellValue());
            assertEquals(18.0, row1.getCell(18).getNumericCellValue());
        } catch (Exception ex) {
            throw new AssertionError("Impossible de relire le classeur Excel généré", ex);
        }
    }
}
