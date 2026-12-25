package com.iit.stages.controller.rest;

import com.iit.stages.service.IExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur REST dédié aux exports administratifs (CSV) pour l'interface CSR.
 */
@RestController
@RequestMapping("/api/v1/exports")
@Tag(name = "Exports", description = "Exports administratifs des stages (CSV)")
public class ExportRestController {

    private final IExportService exportService;

    public ExportRestController(IExportService exportService) {
        this.exportService = exportService;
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
}
