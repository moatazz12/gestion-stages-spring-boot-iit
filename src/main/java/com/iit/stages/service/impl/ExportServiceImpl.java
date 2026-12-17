package com.iit.stages.service.impl;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.ResourceNotFoundException;
import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.EvaluationStage;
import com.iit.stages.model.Stage;
import com.iit.stages.repository.StageRepository;
import com.iit.stages.service.IExportService;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implémentation du service d'exportation CSV (UTF-8) et PDF (OpenPDF) des stages.
 */
@Service
@Transactional(readOnly = true)
public class ExportServiceImpl implements IExportService {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final StageRepository stageRepository;

    public ExportServiceImpl(StageRepository stageRepository) {
        this.stageRepository = stageRepository;
    }

    @Override
    public byte[] exporterStagesCsv(List<Stage> stages) {
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
        sb.append("ID,Titre,Etudiant,Filiere,Entreprise,Encadrant,DateDebut,DateFin,Statut,Avancement(%)\n");

        if (stages != null) {
            for (Stage stage : stages) {
                String nomEtudiant = stage.getEtudiant() != null ? stage.getEtudiant().getNomComplet() : "";
                String filiere = stage.getEtudiant() != null ? stage.getEtudiant().getFiliere() : "";
                String entreprise = stage.getEntreprise() != null ? stage.getEntreprise().getNom() : "";
                String encadrant = stage.getEnseignant() != null ? stage.getEnseignant().getNomComplet() : "Non affecté";
                String dateDebut = stage.getDateDebut() != null ? stage.getDateDebut().format(FORMAT_DATE) : "";
                String dateFin = stage.getDateFin() != null ? stage.getDateFin().format(FORMAT_DATE) : "";
                String statut = stage.getStatut() != null ? stage.getStatut().name() : "";

                sb.append(stage.getId() != null ? stage.getId() : "").append(',')
                        .append(echapperCsv(stage.getTitre())).append(',')
                        .append(echapperCsv(nomEtudiant)).append(',')
                        .append(echapperCsv(filiere)).append(',')
                        .append(echapperCsv(entreprise)).append(',')
                        .append(echapperCsv(encadrant)).append(',')
                        .append(echapperCsv(dateDebut)).append(',')
                        .append(echapperCsv(dateFin)).append(',')
                        .append(echapperCsv(statut)).append(',')
                        .append(stage.getPourcentageAvancement())
                        .append('\n');
            }
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public byte[] exporterTousLesStagesCsv() {
        return exporterStagesCsv(stageRepository.findAll());
    }

    @Override
    public byte[] exporterFicheStagePdf(Long stageId) {
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", stageId));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 40, 40);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            Font fontTitre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(22, 60, 115));
            Font fontSousTitre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.DARK_GRAY);
            Font fontNormal = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Font fontEnteteTableau = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);

            Paragraph entete = new Paragraph("Institut International de Technologie (IIT) — Fiche de Stage", fontTitre);
            entete.setAlignment(Element.ALIGN_CENTER);
            entete.setSpacingAfter(14);
            document.add(entete);

            Paragraph infos = new Paragraph();
            infos.setFont(fontNormal);
            infos.add("Titre du stage : " + valeurOuVide(stage.getTitre()) + "\n");
            infos.add("Technologies : " + valeurOuVide(stage.getTechnologies()) + "\n");
            infos.add("Période : du "
                    + (stage.getDateDebut() != null ? stage.getDateDebut().format(FORMAT_DATE) : "-")
                    + " au "
                    + (stage.getDateFin() != null ? stage.getDateFin().format(FORMAT_DATE) : "-") + "\n");
            infos.add("Statut : " + (stage.getStatut() != null ? stage.getStatut().name() : "-")
                    + "   |   Avancement : " + stage.getPourcentageAvancement() + " %\n\n");

            if (stage.getEtudiant() != null) {
                infos.add("Étudiant : " + stage.getEtudiant().getNomComplet()
                        + " (Carte : " + valeurOuVide(stage.getEtudiant().getNumeroCarte())
                        + ", Filière : " + valeurOuVide(stage.getEtudiant().getFiliere()) + ")\n");
            }
            if (stage.getEntreprise() != null) {
                infos.add("Entreprise d'accueil : " + valeurOuVide(stage.getEntreprise().getNom())
                        + " — " + valeurOuVide(stage.getEntreprise().getVille())
                        + " (Tuteur : " + valeurOuVide(stage.getEntreprise().getTuteurEntreprise()) + ")\n");
            }
            String encadrantTexte = stage.getEnseignant() != null
                    ? stage.getEnseignant().getNomComplet() + " (" + valeurOuVide(stage.getEnseignant().getGrade()) + ")"
                    : "Non encore affecté";
            infos.add("Enseignant encadrant : " + encadrantTexte + "\n");
            infos.setSpacingAfter(14);
            document.add(infos);

            Paragraph titreEtapes = new Paragraph("Étapes de progression", fontSousTitre);
            titreEtapes.setSpacingAfter(6);
            document.add(titreEtapes);

            PdfPTable table = new PdfPTable(new float[]{1f, 4f, 2f, 2f});
            table.setWidthPercentage(100);
            ajouterCelluleEntete(table, "#", fontEnteteTableau);
            ajouterCelluleEntete(table, "Étape", fontEnteteTableau);
            ajouterCelluleEntete(table, "Échéance", fontEnteteTableau);
            ajouterCelluleEntete(table, "Statut", fontEnteteTableau);

            for (EtapeProgression etape : stage.getEtapes()) {
                table.addCell(new Phrase(String.valueOf(etape.getOrdre()), fontNormal));
                table.addCell(new Phrase(valeurOuVide(etape.getTitre()), fontNormal));
                table.addCell(new Phrase(
                        etape.getDateEcheance() != null ? etape.getDateEcheance().format(FORMAT_DATE) : "-",
                        fontNormal));
                table.addCell(new Phrase(
                        etape.getStatut() != null ? etape.getStatut().name() : "-",
                        fontNormal));
            }
            table.setSpacingAfter(14);
            document.add(table);

            EvaluationStage evaluation = stage.getEvaluation();
            if (evaluation != null) {
                Paragraph evalBloc = new Paragraph("Évaluation finale", fontSousTitre);
                evalBloc.setSpacingAfter(4);
                document.add(evalBloc);

                Paragraph evalDetails = new Paragraph();
                evalDetails.setFont(fontNormal);
                evalDetails.add("Note encadrant : "
                        + (evaluation.getNoteEncadrant() != null ? evaluation.getNoteEncadrant() + " / 20" : "Non attribuée")
                        + "\n");
                evalDetails.add("Date de soutenance : "
                        + (evaluation.getDateSoutenance() != null ? evaluation.getDateSoutenance().format(FORMAT_DATE) : "-")
                        + "\n");
                evalDetails.add("Appréciation : " + valeurOuVide(evaluation.getAppreciationFinale()) + "\n");
                document.add(evalDetails);
            }

            document.close();
        } catch (DocumentException ex) {
            throw new BusinessException("Erreur lors de la génération de la fiche PDF : " + ex.getMessage());
        }

        return out.toByteArray();
    }

    private void ajouterCelluleEntete(PdfPTable table, String texte, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(texte, font));
        cell.setBackgroundColor(new Color(22, 60, 115));
        cell.setPadding(6);
        table.addCell(cell);
    }

    private String echapperCsv(String valeur) {
        if (valeur == null) {
            return "\"\"";
        }
        String propre = valeur.replace("\"", "\"\"");
        return "\"" + propre + "\"";
    }

    private String valeurOuVide(String valeur) {
        return valeur != null ? valeur : "-";
    }
}
