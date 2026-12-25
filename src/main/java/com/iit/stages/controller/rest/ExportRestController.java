package com.iit.stages.controller.rest;

import com.iit.stages.exception.UnauthorizedActionException;
import com.iit.stages.model.Stage;
import com.iit.stages.service.IExportService;
import com.iit.stages.service.IStageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur REST dédié aux exports administratifs et pédagogiques (CSV et PDF) pour l'interface CSR.
 */
@RestController
@RequestMapping("/api/v1/exports")
@Tag(name = "Exports", description = "Exports des stages aux formats Excel (.xlsx), CSV et PDF")
public class ExportRestController {

    private final IExportService exportService;
    private final IStageService stageService;

    public ExportRestController(IExportService exportService, IStageService stageService) {
        this.exportService = exportService;
        this.stageService = stageService;
    }

    @GetMapping("/stages.csv")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Exporter la liste complète des stages au format CSV")
    public ResponseEntity<byte[]> exporterStagesCsv() {
        byte[] csv = exportService.exporterTousLesStagesCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"stages-iit.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv);
    }

    @GetMapping("/stages.xlsx")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Exporter la liste complète des stages au format Microsoft Excel (.xlsx)")
    public ResponseEntity<byte[]> exporterStagesExcel() {
        byte[] xlsx = exportService.exporterTousLesStagesExcel();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"stages-iit.xlsx\"")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(xlsx);
    }

    @GetMapping("/stages/{id}/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT', 'ETUDIANT')")
    @Operation(summary = "Consulter ou télécharger la fiche PDF officielle d'un stage")
    public ResponseEntity<byte[]> exporterFicheStagePdf(@PathVariable Long id,
                                                        @RequestParam(defaultValue = "false") boolean download,
                                                        Authentication authentication) {
        verifierAccesStage(id, authentication);
        byte[] pdf = exportService.exporterFicheStagePdf(id);
        String filename = exportService.genererNomFichierPdf(id);
        String disposition = download ? "attachment" : "inline";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition + "; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    private void verifierAccesStage(Long stageId, Authentication authentication) {
        Stage stage = stageService.trouverParId(stageId);
        if (hasRole(authentication, "ROLE_ADMIN")) {
            return;
        }
        String email = authentication.getName();
        if (hasRole(authentication, "ROLE_ENSEIGNANT")) {
            if (stage.getEnseignant() != null && stage.getEnseignant().getEmail().equalsIgnoreCase(email)) {
                return;
            }
            throw new UnauthorizedActionException("Vous n'êtes pas l'encadrant affecté à ce stage.");
        }
        if (hasRole(authentication, "ROLE_ETUDIANT")) {
            if (stage.getEtudiant() != null && stage.getEtudiant().getEmail().equalsIgnoreCase(email)) {
                return;
            }
            throw new UnauthorizedActionException("Vous ne pouvez exporter que la fiche PDF de votre propre stage.");
        }
        throw new UnauthorizedActionException("Accès non autorisé à cette fiche PDF.");
    }

    private boolean hasRole(Authentication authentication, String role) {
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (role.equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }
}
