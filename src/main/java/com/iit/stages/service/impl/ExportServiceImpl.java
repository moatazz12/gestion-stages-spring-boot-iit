package com.iit.stages.service.impl;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.ResourceNotFoundException;
import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.EvaluationStage;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Observation;
import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutEtape;
import com.iit.stages.model.enums.StatutReunion;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.model.enums.TypeLivrable;
import com.iit.stages.repository.StageRepository;
import com.iit.stages.service.IExportService;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implémentation du service d'exportation CSV (UTF-8 enrichi) et PDF officiel (OpenPDF).
 */
@Service
@Transactional(readOnly = true)
public class ExportServiceImpl implements IExportService {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMAT_DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Palette institutionnelle IIT (Bleu Royal & Or)
    private static final Color IIT_NAVY = new Color(11, 59, 130);
    private static final Color IIT_NAVY_DARK = new Color(7, 40, 90);
    private static final Color IIT_GOLD = new Color(245, 184, 0);
    private static final Color BG_LIGHT = new Color(244, 247, 251);
    private static final Color BG_ZEBRA = new Color(248, 250, 252);
    private static final Color BG_CALLOUT = new Color(235, 243, 255);
    private static final Color BG_SUCCESS = new Color(232, 248, 240);
    private static final Color BG_DANGER = new Color(254, 236, 236);
    private static final Color BORDER_SOFT = new Color(214, 222, 234);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color COLOR_SUCCESS = new Color(5, 150, 105);
    private static final Color COLOR_WARNING = new Color(180, 115, 0);
    private static final Color COLOR_DANGER = new Color(185, 28, 28);

    private final StageRepository stageRepository;

    public ExportServiceImpl(StageRepository stageRepository) {
        this.stageRepository = stageRepository;
    }

    @Override
    public byte[] exporterStagesCsv(List<Stage> stages) {
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
        sb.append("ID,Titre du stage,Technologies,Etudiant,Numero Carte,Email Etudiant,Filiere,Promotion,")
                .append("Entreprise,Ville Entreprise,Tuteur Entreprise,Encadrant Academique,")
                .append("Date Debut,Date Fin,Statut,Avancement (%),Etapes Validees,Livrables,Note (/20),Date Soutenance\n");

        if (stages != null) {
            for (Stage stage : stages) {
                String nomEtudiant = stage.getEtudiant() != null ? stage.getEtudiant().getNomComplet().trim() : "";
                String numCarte = stage.getEtudiant() != null ? stage.getEtudiant().getNumeroCarte() : "";
                String emailEtudiant = stage.getEtudiant() != null ? stage.getEtudiant().getEmail() : "";
                String filiere = stage.getEtudiant() != null ? stage.getEtudiant().getFiliere() : "";
                String promotion = stage.getEtudiant() != null ? stage.getEtudiant().getPromotion() : "";

                String entreprise = stage.getEntreprise() != null ? stage.getEntreprise().getNom() : "";
                String villeEntreprise = stage.getEntreprise() != null ? stage.getEntreprise().getVille() : "";
                String tuteur = stage.getEntreprise() != null ? stage.getEntreprise().getTuteurEntreprise() : "";

                String encadrant = stage.getEnseignant() != null
                        ? stage.getEnseignant().getNomComplet().trim()
                        : "Non affecté";
                String dateDebut = stage.getDateDebut() != null ? stage.getDateDebut().format(FORMAT_DATE) : "";
                String dateFin = stage.getDateFin() != null ? stage.getDateFin().format(FORMAT_DATE) : "";
                String statut = libelleStatutStage(stage.getStatut());

                int totalEtapes = stage.getEtapes() != null ? stage.getEtapes().size() : 0;
                int etapesValidees = 0;
                if (stage.getEtapes() != null) {
                    for (EtapeProgression etape : stage.getEtapes()) {
                        if (etape.getStatut() == StatutEtape.VALIDEE) {
                            etapesValidees++;
                        }
                    }
                }
                String ratioEtapes = etapesValidees + "/" + totalEtapes;
                int nbLivrables = stage.getLivrables() != null ? stage.getLivrables().size() : 0;

                EvaluationStage eval = stage.getEvaluation();
                String note = (eval != null && eval.getNoteEncadrant() != null)
                        ? String.valueOf(eval.getNoteEncadrant())
                        : "Non évalué";
                String dateSoutenance = (eval != null && eval.getDateSoutenance() != null)
                        ? eval.getDateSoutenance().format(FORMAT_DATE)
                        : "-";

                sb.append(stage.getId() != null ? stage.getId() : "").append(',')
                        .append(echapperCsv(stage.getTitre())).append(',')
                        .append(echapperCsv(stage.getTechnologies())).append(',')
                        .append(echapperCsv(nomEtudiant)).append(',')
                        .append(echapperCsv(numCarte)).append(',')
                        .append(echapperCsv(emailEtudiant)).append(',')
                        .append(echapperCsv(filiere)).append(',')
                        .append(echapperCsv(promotion)).append(',')
                        .append(echapperCsv(entreprise)).append(',')
                        .append(echapperCsv(villeEntreprise)).append(',')
                        .append(echapperCsv(tuteur)).append(',')
                        .append(echapperCsv(encadrant)).append(',')
                        .append(echapperCsv(dateDebut)).append(',')
                        .append(echapperCsv(dateFin)).append(',')
                        .append(echapperCsv(statut)).append(',')
                        .append(stage.getPourcentageAvancement()).append(',')
                        .append(echapperCsv(ratioEtapes)).append(',')
                        .append(nbLivrables).append(',')
                        .append(echapperCsv(note)).append(',')
                        .append(echapperCsv(dateSoutenance))
                        .append('\n');
            }
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public byte[] exporterTousLesStagesCsv() {
        return exporterStagesCsv(stageRepository.findAll(Sort.by("id").ascending()));
    }

    @Override
    public byte[] exporterStagesExcel(List<Stage> stages) {
        String[] headers = {
            "ID", "Titre du stage", "Technologies", "Étudiant", "N° Carte", "Email Étudiant",
            "Filière", "Promotion", "Entreprise", "Ville", "Tuteur Entreprise", "Encadrant Académique",
            "Date Début", "Date Fin", "Statut", "Avancement (%)", "Étapes Validées", "Livrables",
            "Note (/20)", "Date Soutenance"
        };
        int[] maxLengths = new int[headers.length];
        for (int i = 0; i < headers.length; i++) {
            maxLengths[i] = headers[i].length();
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            XSSFSheet sheet = workbook.createSheet("Stages IIT");

            XSSFColor navyColor = new XSSFColor(new byte[]{11, 59, (byte) 130}, null);
            XSSFColor zebraColor = new XSSFColor(new byte[]{(byte) 244, (byte) 247, (byte) 251}, null);
            XSSFColor borderColor = new XSSFColor(new byte[]{(byte) 214, (byte) 222, (byte) 234}, null);
            XSSFColor textDarkColor = new XSSFColor(new byte[]{30, 41, 59}, null);
            XSSFColor whiteColor = new XSSFColor(new byte[]{(byte) 255, (byte) 255, (byte) 255}, null);

            XSSFFont headerFont = workbook.createFont();
            headerFont.setFontName("Calibri");
            headerFont.setFontHeightInPoints((short) 10);
            headerFont.setBold(true);
            headerFont.setColor(whiteColor);

            XSSFCellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(navyColor);
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headerStyle.setWrapText(true);
            appliquerBordures(headerStyle, BorderStyle.THIN, navyColor);

            XSSFFont dataFont = workbook.createFont();
            dataFont.setFontName("Calibri");
            dataFont.setFontHeightInPoints((short) 10);
            dataFont.setColor(textDarkColor);

            XSSFCellStyle evenLeft = creerStyleDonneeExcel(workbook, dataFont, whiteColor, borderColor, HorizontalAlignment.LEFT);
            XSSFCellStyle evenCenter = creerStyleDonneeExcel(workbook, dataFont, whiteColor, borderColor, HorizontalAlignment.CENTER);
            XSSFCellStyle oddLeft = creerStyleDonneeExcel(workbook, dataFont, zebraColor, borderColor, HorizontalAlignment.LEFT);
            XSSFCellStyle oddCenter = creerStyleDonneeExcel(workbook, dataFont, zebraColor, borderColor, HorizontalAlignment.CENTER);

            Row headerRow = sheet.createRow(0);
            headerRow.setHeightInPoints(26f);
            for (int c = 0; c < headers.length; c++) {
                Cell cell = headerRow.createCell(c);
                cell.setCellValue(headers[c]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            if (stages != null) {
                for (Stage stage : stages) {
                    Row row = sheet.createRow(rowIdx);
                    row.setHeightInPoints(20f);
                    boolean isOdd = (rowIdx % 2 == 1);
                    XSSFCellStyle sLeft = isOdd ? oddLeft : evenLeft;
                    XSSFCellStyle sCenter = isOdd ? oddCenter : evenCenter;

                    String nomEtudiant = stage.getEtudiant() != null ? stage.getEtudiant().getNomComplet().trim() : "";
                    String numCarte = stage.getEtudiant() != null ? valeurExcel(stage.getEtudiant().getNumeroCarte()) : "";
                    String emailEtudiant = stage.getEtudiant() != null ? valeurExcel(stage.getEtudiant().getEmail()) : "";
                    String filiere = stage.getEtudiant() != null ? valeurExcel(stage.getEtudiant().getFiliere()) : "";
                    String promotion = stage.getEtudiant() != null ? valeurExcel(stage.getEtudiant().getPromotion()) : "";

                    String entreprise = stage.getEntreprise() != null ? valeurExcel(stage.getEntreprise().getNom()) : "";
                    String ville = stage.getEntreprise() != null ? valeurExcel(stage.getEntreprise().getVille()) : "";
                    String tuteur = stage.getEntreprise() != null ? valeurExcel(stage.getEntreprise().getTuteurEntreprise()) : "";

                    String encadrant = stage.getEnseignant() != null
                            ? stage.getEnseignant().getNomComplet().trim()
                            : "Non affecté";
                    String dateDebut = stage.getDateDebut() != null ? stage.getDateDebut().format(FORMAT_DATE) : "";
                    String dateFin = stage.getDateFin() != null ? stage.getDateFin().format(FORMAT_DATE) : "";
                    String statut = libelleStatutStage(stage.getStatut());

                    int totalEtapes = stage.getEtapes() != null ? stage.getEtapes().size() : 0;
                    int etapesValidees = 0;
                    if (stage.getEtapes() != null) {
                        for (EtapeProgression etape : stage.getEtapes()) {
                            if (etape.getStatut() == StatutEtape.VALIDEE) {
                                etapesValidees++;
                            }
                        }
                    }
                    String ratioEtapes = etapesValidees + "/" + totalEtapes;
                    int nbLivrables = stage.getLivrables() != null ? stage.getLivrables().size() : 0;

                    EvaluationStage eval = stage.getEvaluation();
                    String dateSoutenance = (eval != null && eval.getDateSoutenance() != null)
                            ? eval.getDateSoutenance().format(FORMAT_DATE)
                            : "-";

                    ecrireCelluleNombre(row, 0, stage.getId(), sCenter, maxLengths);
                    ecrireCelluleTexte(row, 1, valeurExcel(stage.getTitre()), sLeft, maxLengths);
                    ecrireCelluleTexte(row, 2, valeurExcel(stage.getTechnologies()), sLeft, maxLengths);
                    ecrireCelluleTexte(row, 3, nomEtudiant, sLeft, maxLengths);
                    ecrireCelluleTexte(row, 4, numCarte, sCenter, maxLengths);
                    ecrireCelluleTexte(row, 5, emailEtudiant, sLeft, maxLengths);
                    ecrireCelluleTexte(row, 6, filiere, sLeft, maxLengths);
                    ecrireCelluleTexte(row, 7, promotion, sCenter, maxLengths);
                    ecrireCelluleTexte(row, 8, entreprise, sLeft, maxLengths);
                    ecrireCelluleTexte(row, 9, ville, sCenter, maxLengths);
                    ecrireCelluleTexte(row, 10, tuteur, sLeft, maxLengths);
                    ecrireCelluleTexte(row, 11, encadrant, sLeft, maxLengths);
                    ecrireCelluleTexte(row, 12, dateDebut, sCenter, maxLengths);
                    ecrireCelluleTexte(row, 13, dateFin, sCenter, maxLengths);
                    ecrireCelluleTexte(row, 14, statut, sCenter, maxLengths);
                    ecrireCelluleNombre(row, 15, stage.getPourcentageAvancement(), sCenter, maxLengths);
                    ecrireCelluleTexte(row, 16, ratioEtapes, sCenter, maxLengths);
                    ecrireCelluleNombre(row, 17, nbLivrables, sCenter, maxLengths);
                    if (eval != null && eval.getNoteEncadrant() != null) {
                        ecrireCelluleNombre(row, 18, eval.getNoteEncadrant(), sCenter, maxLengths);
                    } else {
                        ecrireCelluleTexte(row, 18, "Non évalué", sCenter, maxLengths);
                    }
                    ecrireCelluleTexte(row, 19, dateSoutenance, sCenter, maxLengths);

                    rowIdx++;
                }
            }

            sheet.createFreezePane(0, 1);
            sheet.setAutoFilter(new CellRangeAddress(0, Math.max(0, rowIdx - 1), 0, headers.length - 1));
            for (int c = 0; c < headers.length; c++) {
                int width = Math.min(Math.max((maxLengths[c] + 4) * 256, 2800), 12000);
                sheet.setColumnWidth(c, width);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new BusinessException("Erreur lors de la génération de l'export Excel : " + ex.getMessage());
        }
    }

    @Override
    public byte[] exporterTousLesStagesExcel() {
        return exporterStagesExcel(stageRepository.findAll(Sort.by("id").ascending()));
    }

    @Override
    public String genererNomFichierPdf(Long stageId) {
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", stageId));
        if (stage.getEtudiant() == null) {
            return "fiche-stage-" + stageId + ".pdf";
        }
        String raw = (stage.getEtudiant().getPrenom() != null ? stage.getEtudiant().getPrenom() : "")
                + " "
                + (stage.getEtudiant().getNom() != null ? stage.getEtudiant().getNom() : "");
        String normalized = Normalizer.normalize(raw.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        String slug = normalized.replaceAll("[^A-Za-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        if (slug.isEmpty()) {
            return "fiche-stage-" + stageId + ".pdf";
        }
        return "fiche-stage-" + stageId + "-" + slug + ".pdf";
    }

    private static final class DensitePdf {
        final float marginLR;
        final float marginTop;
        final float marginBottom;
        final float fontBody;
        final float fontSection;
        final float cellPad;
        final float secBefore;
        final float secAfter;
        final float blockAfter;
        final float leading;
        final float sigHeight;
        final float barHeight;

        DensitePdf(float marginLR, float marginTop, float marginBottom,
                   float fontBody, float fontSection, float cellPad,
                   float secBefore, float secAfter, float blockAfter,
                   float leading, float sigHeight, float barHeight) {
            this.marginLR = marginLR;
            this.marginTop = marginTop;
            this.marginBottom = marginBottom;
            this.fontBody = fontBody;
            this.fontSection = fontSection;
            this.cellPad = cellPad;
            this.secBefore = secBefore;
            this.secAfter = secAfter;
            this.blockAfter = blockAfter;
            this.leading = leading;
            this.sigHeight = sigHeight;
            this.barHeight = barHeight;
        }
    }

    private DensitePdf determinerDensitePdf(Stage stage) {
        int nbEtapes = stage.getEtapes() != null ? stage.getEtapes().size() : 0;
        int nbLivrables = stage.getLivrables() != null ? stage.getLivrables().size() : 0;
        int nbReunions = stage.getReunions() != null ? stage.getReunions().size() : 0;
        int nbObservations = stage.getObservations() != null ? stage.getObservations().size() : 0;
        int totalRows = nbEtapes + nbLivrables + nbReunions + nbObservations;

        if (totalRows >= 13) {
            return new DensitePdf(24f, 18f, 16f, 7.4f, 9.1f, 3.2f, 4.5f, 2.5f, 5.5f, 9.8f, 48f, 14f);
        }
        if (totalRows >= 9) {
            return new DensitePdf(25f, 19f, 17f, 7.7f, 9.4f, 3.6f, 5.2f, 2.7f, 6f, 10.2f, 50f, 14.5f);
        }
        return new DensitePdf(26f, 22f, 20f, 8.5f, 10.2f, 4.9f, 8f, 3.8f, 9f, 12.2f, 60f, 16f);
    }

    @Override
    public byte[] exporterFicheStagePdf(Long stageId) {
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", stageId));

        DensitePdf d = determinerDensitePdf(stage);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, d.marginLR, d.marginLR, d.marginTop, d.marginBottom);

        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            document.open();

            Font fontBannerTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, d.fontSection + 3.2f, Color.WHITE);
            Font fontBannerSub = FontFactory.getFont(FontFactory.HELVETICA_BOLD, d.fontBody + 1.2f, IIT_GOLD);
            Font fontBannerMeta = FontFactory.getFont(FontFactory.HELVETICA, d.fontBody - 0.2f, new Color(220, 232, 248));
            Font fontSection = FontFactory.getFont(FontFactory.HELVETICA_BOLD, d.fontSection, IIT_NAVY_DARK);
            Font fontCardTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, d.fontBody + 0.9f, IIT_NAVY);
            Font fontLabel = FontFactory.getFont(FontFactory.HELVETICA_BOLD, d.fontBody, TEXT_MUTED);
            Font fontBody = FontFactory.getFont(FontFactory.HELVETICA, d.fontBody, TEXT_DARK);
            Font fontBodyBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, d.fontBody, TEXT_DARK);
            Font fontMuted = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, d.fontBody - 0.3f, TEXT_MUTED);
            Font fontHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, d.fontBody - 0.1f, Color.WHITE);
            Font fontNote = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12f, COLOR_SUCCESS);

            // 1. Bandeau officiel institutionnel IIT (Bleu Royal + liseré Or + Logo)
            document.add(construireBandeauEntete(stage, d, fontBannerTitle, fontBannerSub, fontBannerMeta));

            // 2. Grille d'identité 2 colonnes (Étudiant | Entreprise & Encadrant)
            document.add(construireGrilleIdentite(stage, d, fontCardTitle, fontLabel, fontBody, fontBodyBold));

            // 3. Présentation du stage, barre de progression & dernière note étudiant
            document.add(construireTitreSection("1. Présentation du Stage & Avancement", d, fontSection));
            document.add(construireBlocStageEtProgression(stage, d, fontLabel, fontBody, fontBodyBold, fontMuted));

            // 4. Tableau des étapes de progression
            document.add(construireTitreSection("2. Étapes de Progression", d, fontSection));
            document.add(construireTableauEtapes(stage.getEtapes(), d, fontHeader, fontBody, fontBodyBold, fontMuted));

            // 5. Tableau des livrables déposés
            document.add(construireTitreSection("3. Livrables Déposés", d, fontSection));
            document.add(construireTableauLivrables(stage.getLivrables(), d, fontHeader, fontBody, fontBodyBold, fontMuted));

            // 6. Suivi pédagogique (Réunions & Observations)
            if ((stage.getReunions() != null && !stage.getReunions().isEmpty())
                    || (stage.getObservations() != null && !stage.getObservations().isEmpty())) {
                document.add(construireTitreSection("4. Suivi Pédagogique", d, fontSection));
                if (stage.getReunions() != null && !stage.getReunions().isEmpty()) {
                    document.add(construireTableauReunions(stage.getReunions(), d, fontHeader, fontBody, fontBodyBold));
                }
                if (stage.getObservations() != null && !stage.getObservations().isEmpty()) {
                    document.add(construireTableauObservations(stage.getObservations(), d, fontHeader, fontBody, fontBodyBold));
                }
            }

            // 7. Évaluation finale
            String numeroEval = ((stage.getReunions() != null && !stage.getReunions().isEmpty())
                    || (stage.getObservations() != null && !stage.getObservations().isEmpty())) ? "5." : "4.";
            document.add(construireTitreSection(numeroEval + " Évaluation Finale", d, fontSection));
            document.add(construireBlocEvaluation(stage.getEvaluation(), d, fontLabel, fontBody, fontBodyBold, fontNote, fontMuted));

            // 8. Zone officielle des signatures et cachet ancrée en bas de la page 1
            float currentY = writer.getVerticalPosition(true);
            float neededForBottom = d.sigHeight + 36f;
            float extraSpace = currentY - document.bottom() - neededForBottom;
            PdfPTable blocSignatures = construireBlocSignatures(fontLabel, d.sigHeight);
            if (extraSpace > 12f) {
                blocSignatures.setSpacingBefore(Math.min(extraSpace - 8f, 180f));
            }
            document.add(blocSignatures);

            // Pied de page discret
            Paragraph pied = new Paragraph(
                    "Institut International de Technologie (IIT) — Sfax, Tunisie  •  Document généré automatiquement le "
                            + LocalDateTime.now().format(FORMAT_DATE_HEURE),
                    fontMuted);
            pied.setAlignment(Element.ALIGN_CENTER);
            pied.setSpacingBefore(5);
            document.add(pied);

            document.close();
        } catch (DocumentException ex) {
            throw new BusinessException("Erreur lors de la génération de la fiche PDF : " + ex.getMessage());
        }

        return out.toByteArray();
    }

    private PdfPTable construireBandeauEntete(Stage stage,
                                              DensitePdf d,
                                              Font fontTitle,
                                              Font fontSub,
                                              Font fontMeta) {
        PdfPTable banner = new PdfPTable(new float[]{1.45f, 4.55f});
        banner.setWidthPercentage(100);
        banner.setSpacingAfter(d.blockAfter);

        // Cellule Logo sur fond blanc propre
        PdfPCell logoCell = new PdfPCell();
        logoCell.setBackgroundColor(Color.WHITE);
        logoCell.setBorderColor(IIT_NAVY);
        logoCell.setBorderWidth(1f);
        logoCell.setBorderWidthBottom(2.5f);
        logoCell.setBorderColorBottom(IIT_GOLD);
        logoCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        logoCell.setPadding(4);

        Image logo = chargerLogoIit();
        if (logo != null) {
            logo.scaleToFit(78, 36);
            logo.setAlignment(Element.ALIGN_CENTER);
            logoCell.addElement(logo);
        } else {
            Paragraph fallback = new Paragraph("IIT", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, IIT_NAVY));
            fallback.setAlignment(Element.ALIGN_CENTER);
            logoCell.addElement(fallback);
        }
        banner.addCell(logoCell);

        // Cellule Titre Bleu Royal
        PdfPCell titleCell = new PdfPCell();
        titleCell.setBackgroundColor(IIT_NAVY);
        titleCell.setBorderColor(IIT_NAVY);
        titleCell.setBorderWidth(1f);
        titleCell.setBorderWidthBottom(2.5f);
        titleCell.setBorderColorBottom(IIT_GOLD);
        titleCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        titleCell.setPaddingLeft(11);
        titleCell.setPaddingRight(10);
        titleCell.setPaddingTop(5);
        titleCell.setPaddingBottom(5);

        Paragraph pInst = new Paragraph("INSTITUT INTERNATIONAL DE TECHNOLOGIE (IIT)", fontTitle);
        Paragraph pDoc = new Paragraph("FICHE OFFICIELLE DE SUIVI DE STAGE", fontSub);
        pDoc.setSpacingBefore(1);
        String ref = "Réf. STAGE-" + (stage.getId() != null ? stage.getId() : "0")
                + "   |   Éditée le " + LocalDateTime.now().format(FORMAT_DATE_HEURE);
        Paragraph pMeta = new Paragraph(ref, fontMeta);
        pMeta.setSpacingBefore(1.5f);

        titleCell.addElement(pInst);
        titleCell.addElement(pDoc);
        titleCell.addElement(pMeta);
        banner.addCell(titleCell);

        return banner;
    }

    private Image chargerLogoIit() {
        try {
            ClassPathResource res = new ClassPathResource("static/images/iit-logo-officiel.png");
            if (!res.exists()) {
                return null;
            }
            try (InputStream is = res.getInputStream()) {
                byte[] bytes = is.readAllBytes();
                return Image.getInstance(bytes);
            }
        } catch (Exception ignored) {
            return null;
        }
    }

    private PdfPTable construireGrilleIdentite(Stage stage,
                                               DensitePdf d,
                                               Font fontCardTitle,
                                               Font fontLabel,
                                               Font fontBody,
                                               Font fontBodyBold) {
        PdfPTable grid = new PdfPTable(new float[]{1f, 0.03f, 1f});
        grid.setWidthPercentage(100);
        grid.setSpacingAfter(d.blockAfter);

        // Carte gauche : Étudiant
        PdfPCell left = creerCelluleCarte(d);
        Paragraph etuTitle = new Paragraph("ÉTUDIANT STAGIAIRE", fontCardTitle);
        etuTitle.setSpacingAfter(2.5f);
        left.addElement(etuTitle);
        if (stage.getEtudiant() != null) {
            ajouterLigneInfo(left, "Nom complet : ", stage.getEtudiant().getNomComplet().trim(), fontLabel, fontBodyBold, d.leading);
            ajouterLigneInfo(left, "N° Carte : ", valeurOuVide(stage.getEtudiant().getNumeroCarte()), fontLabel, fontBody, d.leading);
            ajouterLigneInfo(left, "Email : ", valeurOuVide(stage.getEtudiant().getEmail()), fontLabel, fontBody, d.leading);
            ajouterLigneInfo(left, "Filière : ", valeurOuVide(stage.getEtudiant().getFiliere()), fontLabel, fontBody, d.leading);
            String nivPromo = valeurOuVide(stage.getEtudiant().getNiveau())
                    + (stage.getEtudiant().getPromotion() != null ? " (" + stage.getEtudiant().getPromotion() + ")" : "");
            ajouterLigneInfo(left, "Niveau / Promo : ", nivPromo, fontLabel, fontBody, d.leading);
            ajouterLigneInfo(left, "Téléphone : ", valeurOuVide(stage.getEtudiant().getTelephone()), fontLabel, fontBody, d.leading);
        } else {
            left.addElement(new Phrase("-", fontBody));
        }
        grid.addCell(left);

        // Espace entre les deux cartes
        PdfPCell spacer = new PdfPCell(new Phrase(""));
        spacer.setBorder(Rectangle.NO_BORDER);
        grid.addCell(spacer);

        // Carte droite : Entreprise & Encadrant
        PdfPCell right = creerCelluleCarte(d);
        Paragraph entTitle = new Paragraph("ENTREPRISE & ENCADREMENT", fontCardTitle);
        entTitle.setSpacingAfter(2.5f);
        right.addElement(entTitle);
        if (stage.getEntreprise() != null) {
            ajouterLigneInfo(right, "Entreprise : ", valeurOuVide(stage.getEntreprise().getNom()), fontLabel, fontBodyBold, d.leading);
            ajouterLigneInfo(right, "Secteur / Ville : ",
                    valeurOuVide(stage.getEntreprise().getSecteur()) + " — " + valeurOuVide(stage.getEntreprise().getVille()),
                    fontLabel, fontBody, d.leading);
            ajouterLigneInfo(right, "Tuteur entreprise : ", valeurOuVide(stage.getEntreprise().getTuteurEntreprise()), fontLabel, fontBody, d.leading);
        } else {
            ajouterLigneInfo(right, "Entreprise : ", "-", fontLabel, fontBody, d.leading);
        }
        if (stage.getEnseignant() != null) {
            ajouterLigneInfo(right, "Encadrant : ", stage.getEnseignant().getNomComplet().trim(), fontLabel, fontBodyBold, d.leading);
            ajouterLigneInfo(right, "Grade : ", valeurOuVide(stage.getEnseignant().getGrade()), fontLabel, fontBody, d.leading);
            ajouterLigneInfo(right, "Spécialité : ", valeurOuVide(stage.getEnseignant().getSpecialite()), fontLabel, fontBody, d.leading);
        } else {
            ajouterLigneInfo(right, "Encadrant : ", "Non encore affecté", fontLabel, fontBody, d.leading);
        }
        grid.addCell(right);

        return grid;
    }

    private PdfPTable construireBlocStageEtProgression(Stage stage,
                                                       DensitePdf d,
                                                       Font fontLabel,
                                                       Font fontBody,
                                                       Font fontBodyBold,
                                                       Font fontMuted) {
        PdfPTable box = new PdfPTable(1);
        box.setWidthPercentage(100);
        box.setSpacingAfter(d.blockAfter);

        PdfPCell cell = creerCelluleCarte(d);
        ajouterLigneInfo(cell, "Sujet du stage : ", valeurOuVide(stage.getTitre()), fontLabel, fontBodyBold, d.leading);
        if (stage.getDescription() != null && !stage.getDescription().isBlank()) {
            ajouterLigneInfo(cell, "Description : ", stage.getDescription(), fontLabel, fontBody, d.leading);
        }
        ajouterLigneInfo(cell, "Technologies : ", valeurOuVide(stage.getTechnologies()), fontLabel, fontBody, d.leading);
        String periode = "du "
                + (stage.getDateDebut() != null ? stage.getDateDebut().format(FORMAT_DATE) : "-")
                + " au "
                + (stage.getDateFin() != null ? stage.getDateFin().format(FORMAT_DATE) : "-");
        ajouterLigneInfo(cell, "Période : ", periode, fontLabel, fontBody, d.leading);
        ajouterLigneInfo(cell, "Statut officiel : ", libelleStatutStage(stage.getStatut()), fontLabel, fontBodyBold, d.leading);

        // Barre de progression visuelle
        int pct = Math.max(0, Math.min(100, stage.getPourcentageAvancement()));
        PdfPTable barWrapper = pct >= 100
                ? new PdfPTable(1)
                : new PdfPTable(new float[]{Math.max(1f, pct), 100 - pct});
        barWrapper.setWidthPercentage(100);
        barWrapper.setSpacingBefore(4);
        barWrapper.setSpacingAfter(2);

        Color fillColor = pct >= 100 ? COLOR_SUCCESS : (pct >= 40 ? IIT_NAVY : IIT_GOLD);
        Font fontBar = FontFactory.getFont(FontFactory.HELVETICA_BOLD, d.fontBody - 0.2f, pct >= 40 ? Color.WHITE : TEXT_DARK);
        PdfPCell done = new PdfPCell(new Phrase(pct >= 15 ? pct + " %" : "", fontBar));
        done.setBackgroundColor(pct == 0 ? BORDER_SOFT : fillColor);
        done.setBorder(Rectangle.NO_BORDER);
        done.setHorizontalAlignment(Element.ALIGN_CENTER);
        done.setVerticalAlignment(Element.ALIGN_MIDDLE);
        done.setPaddingTop(0f);
        done.setPaddingBottom(2f);
        done.setFixedHeight(d.barHeight);
        barWrapper.addCell(done);

        if (pct < 100) {
            PdfPCell todo = new PdfPCell(new Phrase(pct < 15 ? pct + " %" : "",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, d.fontBody - 0.2f, TEXT_DARK)));
            todo.setBackgroundColor(new Color(226, 232, 240));
            todo.setBorder(Rectangle.NO_BORDER);
            todo.setHorizontalAlignment(Element.ALIGN_CENTER);
            todo.setVerticalAlignment(Element.ALIGN_MIDDLE);
            todo.setPaddingTop(0f);
            todo.setPaddingBottom(2f);
            todo.setFixedHeight(d.barHeight);
            barWrapper.addCell(todo);
        }
        cell.addElement(barWrapper);

        // Dernière note d'avancement saisie par l'étudiant
        if (stage.getDerniereDeclarationAvancement() != null && !stage.getDerniereDeclarationAvancement().isBlank()) {
            PdfPTable noteBox = new PdfPTable(1);
            noteBox.setWidthPercentage(100);
            noteBox.setSpacingBefore(3.5f);
            PdfPCell noteCell = new PdfPCell();
            noteCell.setBackgroundColor(BG_CALLOUT);
            noteCell.setBorderColor(BORDER_SOFT);
            noteCell.setBorderWidth(0.5f);
            noteCell.setBorderWidthLeft(2.5f);
            noteCell.setBorderColorLeft(IIT_NAVY);
            noteCell.setPadding(d.cellPad);
            String horodatage = stage.getDateDernierAvancement() != null
                    ? " (" + stage.getDateDernierAvancement().format(FORMAT_DATE_HEURE) + ")"
                    : "";
            noteCell.addElement(new Phrase("Dernière note étudiant" + horodatage + " : "
                    + stage.getDerniereDeclarationAvancement(), fontBody));
            noteBox.addCell(noteCell);
            cell.addElement(noteBox);
        } else {
            Paragraph noNote = new Paragraph("Avancement officiel calculé automatiquement selon les étapes validées.", fontMuted);
            noNote.setSpacingBefore(2);
            cell.addElement(noNote);
        }

        box.addCell(cell);
        return box;
    }

    private PdfPTable construireTableauEtapes(List<EtapeProgression> etapes,
                                              DensitePdf d,
                                              Font fontHeader,
                                              Font fontBody,
                                              Font fontBodyBold,
                                              Font fontMuted) {
        PdfPTable table = new PdfPTable(new float[]{0.6f, 2.8f, 1.5f, 1.6f, 3.5f});
        table.setWidthPercentage(100);
        table.setSpacingAfter(d.blockAfter);

        ajouterCelluleEntete(table, "#", fontHeader, Element.ALIGN_CENTER, d.cellPad);
        ajouterCelluleEntete(table, "Étape", fontHeader, Element.ALIGN_LEFT, d.cellPad);
        ajouterCelluleEntete(table, "Échéance", fontHeader, Element.ALIGN_CENTER, d.cellPad);
        ajouterCelluleEntete(table, "Statut", fontHeader, Element.ALIGN_CENTER, d.cellPad);
        ajouterCelluleEntete(table, "Commentaire encadrant", fontHeader, Element.ALIGN_LEFT, d.cellPad);

        if (etapes == null || etapes.isEmpty()) {
            ajouterLigneVide(table, 5, "Aucune étape enregistrée.", fontMuted, d.cellPad);
            return table;
        }

        int i = 0;
        for (EtapeProgression etape : etapes) {
            Color bg = (i % 2 == 1) ? BG_ZEBRA : Color.WHITE;
            ajouterCelluleDonnee(table, String.valueOf(etape.getOrdre()), fontBodyBold, bg, Element.ALIGN_CENTER, d.cellPad);
            ajouterCelluleDonnee(table, valeurOuVide(etape.getTitre()), fontBodyBold, bg, Element.ALIGN_LEFT, d.cellPad);
            ajouterCelluleDonnee(table,
                    etape.getDateEcheance() != null ? etape.getDateEcheance().format(FORMAT_DATE) : "-",
                    fontBody, bg, Element.ALIGN_CENTER, d.cellPad);

            Color statutColor = switch (etape.getStatut() != null ? etape.getStatut() : StatutEtape.A_FAIRE) {
                case VALIDEE -> COLOR_SUCCESS;
                case SOUMISE -> COLOR_WARNING;
                case A_REVOIR -> COLOR_DANGER;
                default -> TEXT_MUTED;
            };
            Font fontStatut = FontFactory.getFont(FontFactory.HELVETICA_BOLD, d.fontBody - 0.1f, statutColor);
            ajouterCelluleDonnee(table, libelleStatutEtape(etape.getStatut()), fontStatut, bg, Element.ALIGN_CENTER, d.cellPad);
            ajouterCelluleDonnee(table, valeurOuVide(etape.getCommentaireValidation()), fontBody, bg, Element.ALIGN_LEFT, d.cellPad);
            i++;
        }
        return table;
    }

    private PdfPTable construireTableauLivrables(List<Livrable> livrables,
                                                 DensitePdf d,
                                                 Font fontHeader,
                                                 Font fontBody,
                                                 Font fontBodyBold,
                                                 Font fontMuted) {
        PdfPTable table = new PdfPTable(new float[]{2.8f, 2.1f, 0.8f, 2.9f, 1.4f});
        table.setWidthPercentage(100);
        table.setSpacingAfter(d.blockAfter);

        ajouterCelluleEntete(table, "Titre", fontHeader, Element.ALIGN_LEFT, d.cellPad);
        ajouterCelluleEntete(table, "Type", fontHeader, Element.ALIGN_LEFT, d.cellPad);
        ajouterCelluleEntete(table, "Ver.", fontHeader, Element.ALIGN_CENTER, d.cellPad);
        ajouterCelluleEntete(table, "Fichier / Lien", fontHeader, Element.ALIGN_LEFT, d.cellPad);
        ajouterCelluleEntete(table, "Déposé le", fontHeader, Element.ALIGN_CENTER, d.cellPad);

        if (livrables == null || livrables.isEmpty()) {
            ajouterLigneVide(table, 5, "Aucun livrable déposé pour le moment.", fontMuted, d.cellPad);
            return table;
        }

        int i = 0;
        for (Livrable liv : livrables) {
            Color bg = (i % 2 == 1) ? BG_ZEBRA : Color.WHITE;
            String ref = (liv.getNomFichier() != null && !liv.getNomFichier().isBlank())
                    ? liv.getNomFichier()
                    : valeurOuVide(liv.getUrlLien());
            ref = tronquerTexte(ref, 48);
            ajouterCelluleDonnee(table, valeurOuVide(liv.getTitre()), fontBodyBold, bg, Element.ALIGN_LEFT, d.cellPad);
            ajouterCelluleDonnee(table, libelleTypeLivrable(liv.getType()), fontBody, bg, Element.ALIGN_LEFT, d.cellPad);
            ajouterCelluleDonnee(table, valeurOuVide(liv.getVersion()), fontBodyBold, bg, Element.ALIGN_CENTER, d.cellPad);
            ajouterCelluleDonnee(table, ref, fontBody, bg, Element.ALIGN_LEFT, d.cellPad);
            ajouterCelluleDonnee(table,
                    liv.getDateDepot() != null ? liv.getDateDepot().format(FORMAT_DATE) : "-",
                    fontBody, bg, Element.ALIGN_CENTER, d.cellPad);
            i++;
        }
        return table;
    }

    private PdfPTable construireTableauReunions(List<ReunionSuivi> reunions,
                                                DensitePdf d,
                                                Font fontHeader,
                                                Font fontBody,
                                                Font fontBodyBold) {
        PdfPTable table = new PdfPTable(new float[]{1.8f, 3.0f, 1.4f, 3.8f});
        table.setWidthPercentage(100);
        table.setSpacingAfter(d.blockAfter - 1f);

        ajouterCelluleEntete(table, "Date réunion", fontHeader, Element.ALIGN_CENTER, d.cellPad);
        ajouterCelluleEntete(table, "Sujet", fontHeader, Element.ALIGN_LEFT, d.cellPad);
        ajouterCelluleEntete(table, "Statut", fontHeader, Element.ALIGN_CENTER, d.cellPad);
        ajouterCelluleEntete(table, "Compte-rendu", fontHeader, Element.ALIGN_LEFT, d.cellPad);

        int i = 0;
        for (ReunionSuivi r : reunions) {
            Color bg = (i % 2 == 1) ? BG_ZEBRA : Color.WHITE;
            ajouterCelluleDonnee(table,
                    r.getDateReunion() != null ? r.getDateReunion().format(FORMAT_DATE_HEURE) : "-",
                    fontBody, bg, Element.ALIGN_CENTER, d.cellPad);
            ajouterCelluleDonnee(table, valeurOuVide(r.getSujet()), fontBodyBold, bg, Element.ALIGN_LEFT, d.cellPad);
            ajouterCelluleDonnee(table, libelleStatutReunion(r.getStatut()), fontBodyBold, bg, Element.ALIGN_CENTER, d.cellPad);
            ajouterCelluleDonnee(table, valeurOuVide(r.getCompteRendu()), fontBody, bg, Element.ALIGN_LEFT, d.cellPad);
            i++;
        }
        return table;
    }

    private PdfPTable construireTableauObservations(List<Observation> observations,
                                                    DensitePdf d,
                                                    Font fontHeader,
                                                    Font fontBody,
                                                    Font fontBodyBold) {
        PdfPTable table = new PdfPTable(new float[]{1.3f, 3.6f, 3.3f, 1.8f});
        table.setWidthPercentage(100);
        table.setSpacingAfter(d.blockAfter);

        ajouterCelluleEntete(table, "Priorité", fontHeader, Element.ALIGN_CENTER, d.cellPad);
        ajouterCelluleEntete(table, "Observation", fontHeader, Element.ALIGN_LEFT, d.cellPad);
        ajouterCelluleEntete(table, "Recommandation", fontHeader, Element.ALIGN_LEFT, d.cellPad);
        ajouterCelluleEntete(table, "Auteur", fontHeader, Element.ALIGN_CENTER, d.cellPad);

        for (Observation obs : observations) {
            boolean critique = obs.isImportante();
            Color bg = critique ? BG_DANGER : Color.WHITE;
            Font fontPrio = FontFactory.getFont(FontFactory.HELVETICA_BOLD, d.fontBody - 0.1f, critique ? COLOR_DANGER : TEXT_MUTED);
            String auteur = obs.getAuteur() != null ? obs.getAuteur().getNomComplet().trim() : "-";
            ajouterCelluleDonnee(table, critique ? "Critique" : "Normale", fontPrio, bg, Element.ALIGN_CENTER, d.cellPad);
            ajouterCelluleDonnee(table, valeurOuVide(obs.getContenu()), fontBodyBold, bg, Element.ALIGN_LEFT, d.cellPad);
            ajouterCelluleDonnee(table, valeurOuVide(obs.getRecommandation()), fontBody, bg, Element.ALIGN_LEFT, d.cellPad);
            ajouterCelluleDonnee(table, auteur, fontBody, bg, Element.ALIGN_CENTER, d.cellPad);
        }
        return table;
    }

    private PdfPTable construireBlocEvaluation(EvaluationStage evaluation,
                                               DensitePdf d,
                                               Font fontLabel,
                                               Font fontBody,
                                               Font fontBodyBold,
                                               Font fontNote,
                                               Font fontMuted) {
        PdfPTable table = new PdfPTable(new float[]{2.2f, 7.8f});
        table.setWidthPercentage(100);
        table.setSpacingAfter(d.blockAfter);

        if (evaluation == null) {
            PdfPCell empty = new PdfPCell(new Phrase("Évaluation finale non encore saisie par l'encadrant.", fontMuted));
            empty.setColspan(2);
            empty.setBackgroundColor(BG_LIGHT);
            empty.setBorderColor(BORDER_SOFT);
            empty.setPadding(d.cellPad + 2.5f);
            empty.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(empty);
            return table;
        }

        PdfPCell noteCell = new PdfPCell();
        noteCell.setBackgroundColor(BG_SUCCESS);
        noteCell.setBorderColor(COLOR_SUCCESS);
        noteCell.setBorderWidth(1f);
        noteCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        noteCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        noteCell.setPadding(d.cellPad + 1.5f);
        String noteStr = evaluation.getNoteEncadrant() != null ? evaluation.getNoteEncadrant() + " / 20" : "-";
        Paragraph pNote = new Paragraph(noteStr, fontNote);
        pNote.setAlignment(Element.ALIGN_CENTER);
        Paragraph pSub = new Paragraph(evaluation.isValidee() ? "VALIDÉE" : "EN ATTENTE", fontLabel);
        pSub.setAlignment(Element.ALIGN_CENTER);
        noteCell.addElement(pNote);
        noteCell.addElement(pSub);
        table.addCell(noteCell);

        PdfPCell detailCell = new PdfPCell();
        detailCell.setBackgroundColor(BG_LIGHT);
        detailCell.setBorderColor(BORDER_SOFT);
        detailCell.setPadding(d.cellPad + 1.5f);
        ajouterLigneInfo(detailCell, "Date de soutenance : ",
                evaluation.getDateSoutenance() != null ? evaluation.getDateSoutenance().format(FORMAT_DATE) : "-",
                fontLabel, fontBodyBold, d.leading);
        ajouterLigneInfo(detailCell, "Appréciation finale : ",
                valeurOuVide(evaluation.getAppreciationFinale()), fontLabel, fontBody, d.leading);
        table.addCell(detailCell);

        return table;
    }

    private PdfPTable construireBlocSignatures(Font fontLabel, float sigHeight) {
        PdfPTable sig = new PdfPTable(new float[]{1f, 0.05f, 1f, 0.05f, 1f});
        sig.setWidthPercentage(100);

        String[] titres = {
            "Signature de l'Étudiant",
            "Visa de l'Encadrant Académique",
            "Cachet Direction des Stages — IIT"
        };
        for (int i = 0; i < titres.length; i++) {
            PdfPCell c = new PdfPCell();
            c.setBorderColor(BORDER_SOFT);
            c.setBorderWidth(0.75f);
            c.setPadding(6);
            c.setFixedHeight(sigHeight);
            Paragraph p = new Paragraph(titres[i], fontLabel);
            p.setAlignment(Element.ALIGN_CENTER);
            c.addElement(p);
            sig.addCell(c);

            if (i < titres.length - 1) {
                PdfPCell sp = new PdfPCell(new Phrase(""));
                sp.setBorder(Rectangle.NO_BORDER);
                sig.addCell(sp);
            }
        }
        return sig;
    }

    private Paragraph construireTitreSection(String texte, DensitePdf d, Font font) {
        Paragraph p = new Paragraph(texte, font);
        p.setSpacingBefore(d.secBefore);
        p.setSpacingAfter(d.secAfter);
        return p;
    }

    private PdfPCell creerCelluleCarte(DensitePdf d) {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(BG_LIGHT);
        cell.setBorderColor(BORDER_SOFT);
        cell.setBorderWidth(0.75f);
        cell.setPadding(d.cellPad + 1.8f);
        return cell;
    }

    private void ajouterLigneInfo(PdfPCell cell, String label, String valeur,
                                  Font fontLabel, Font fontValeur, float leading) {
        Paragraph p = new Paragraph();
        p.add(new Phrase(label, fontLabel));
        p.add(new Phrase(valeur, fontValeur));
        p.setLeading(leading);
        p.setSpacingAfter(1.2f);
        cell.addElement(p);
    }

    private void ajouterCelluleEntete(PdfPTable table, String texte, Font font, int alignement, float pad) {
        PdfPCell cell = new PdfPCell(new Phrase(texte, font));
        cell.setBackgroundColor(IIT_NAVY);
        cell.setBorderColor(IIT_NAVY_DARK);
        cell.setHorizontalAlignment(alignement);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(pad);
        table.addCell(cell);
    }

    private void ajouterCelluleDonnee(PdfPTable table, String texte, Font font, Color bg, int alignement, float pad) {
        PdfPCell cell = new PdfPCell(new Phrase(texte, font));
        cell.setBackgroundColor(bg);
        cell.setBorderColor(BORDER_SOFT);
        cell.setBorderWidth(0.5f);
        cell.setHorizontalAlignment(alignement);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(pad);
        table.addCell(cell);
    }

    private void ajouterLigneVide(PdfPTable table, int colspan, String message, Font fontMuted, float pad) {
        PdfPCell cell = new PdfPCell(new Phrase(message, fontMuted));
        cell.setColspan(colspan);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorderColor(BORDER_SOFT);
        cell.setPadding(pad + 1.5f);
        table.addCell(cell);
    }

    private String tronquerTexte(String texte, int max) {
        if (texte == null || texte.length() <= max) {
            return texte != null ? texte : "-";
        }
        return texte.substring(0, max - 3) + "...";
    }

    private String libelleStatutStage(StatutStage statut) {
        if (statut == null) {
            return "-";
        }
        return switch (statut) {
            case EN_ATTENTE -> "En attente";
            case EN_COURS -> "En cours";
            case VALIDE -> "Validé";
            case TERMINE -> "Terminé";
            case ANNULE -> "Annulé";
        };
    }

    private String libelleStatutEtape(StatutEtape statut) {
        if (statut == null) {
            return "-";
        }
        return switch (statut) {
            case A_FAIRE -> "À faire";
            case EN_COURS -> "En cours";
            case SOUMISE -> "Soumise";
            case VALIDEE -> "Validée";
            case A_REVOIR -> "À revoir";
        };
    }

    private String libelleStatutReunion(StatutReunion statut) {
        if (statut == null) {
            return "-";
        }
        return switch (statut) {
            case PLANIFIEE -> "Planifiée";
            case REALISEE -> "Réalisée";
            case ANNULEE -> "Annulée";
        };
    }

    private String libelleTypeLivrable(TypeLivrable type) {
        if (type == null) {
            return "-";
        }
        return switch (type) {
            case CAHIER_DES_CHARGES -> "Cahier des charges";
            case RAPPORT_INTERMEDIAIRE -> "Rapport intermédiaire";
            case CODE_SOURCE -> "Code source";
            case RAPPORT_FINAL -> "Rapport final";
            case PRESENTATION -> "Présentation";
            case AUTRE -> "Autre";
        };
    }

    private String echapperCsv(String valeur) {
        if (valeur == null) {
            return "\"\"";
        }
        String propre = valeur.replace('\r', ' ').replace('\n', ' ').trim();
        if (!propre.isEmpty()) {
            char premier = propre.charAt(0);
            if (premier == '=' || premier == '+' || premier == '@') {
                propre = "'" + propre;
            }
        }
        propre = propre.replace("\"", "\"\"");
        return "\"" + propre + "\"";
    }

    private XSSFCellStyle creerStyleDonneeExcel(XSSFWorkbook workbook,
                                                XSSFFont font,
                                                XSSFColor bg,
                                                XSSFColor borderColor,
                                                HorizontalAlignment align) {
        XSSFCellStyle style = workbook.createCellStyle();
        style.setFont(font);
        style.setFillForegroundColor(bg);
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(align);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        appliquerBordures(style, BorderStyle.THIN, borderColor);
        return style;
    }

    private void appliquerBordures(XSSFCellStyle style, BorderStyle borderStyle, XSSFColor color) {
        style.setBorderTop(borderStyle);
        style.setBorderBottom(borderStyle);
        style.setBorderLeft(borderStyle);
        style.setBorderRight(borderStyle);
        style.setTopBorderColor(color);
        style.setBottomBorderColor(color);
        style.setLeftBorderColor(color);
        style.setRightBorderColor(color);
    }

    private void ecrireCelluleTexte(Row row, int col, String value, XSSFCellStyle style, int[] maxLengths) {
        Cell cell = row.createCell(col);
        String text = value != null ? value : "";
        cell.setCellValue(text);
        cell.setCellStyle(style);
        if (text.length() > maxLengths[col]) {
            maxLengths[col] = text.length();
        }
    }

    private void ecrireCelluleNombre(Row row, int col, Number value, XSSFCellStyle style, int[] maxLengths) {
        Cell cell = row.createCell(col);
        cell.setCellStyle(style);
        if (value != null) {
            cell.setCellValue(value.doubleValue());
            String str = String.valueOf(value);
            if (str.length() > maxLengths[col]) {
                maxLengths[col] = str.length();
            }
        }
    }

    private String valeurExcel(String valeur) {
        return valeur != null ? valeur.trim() : "";
    }

    private String valeurOuVide(String valeur) {
        return (valeur != null && !valeur.isBlank()) ? valeur : "-";
    }
}
