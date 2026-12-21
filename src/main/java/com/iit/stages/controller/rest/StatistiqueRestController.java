package com.iit.stages.controller.rest;

import com.iit.stages.dto.StatistiquesGlobalesDTO;
import com.iit.stages.dto.mapper.SuiviMapper;
import com.iit.stages.service.IStatistiqueService;
import com.iit.stages.service.StatistiquesGlobales;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur REST exposant les statistiques agrégées pour le tableau de bord Admin CSR (/api/v1/statistiques).
 */
@RestController
@RequestMapping("/api/v1/statistiques")
@Tag(name = "Statistiques", description = "Indicateurs KPI et répartitions agrégées des stages")
public class StatistiqueRestController {

    private final IStatistiqueService statistiqueService;

    public StatistiqueRestController(IStatistiqueService statistiqueService) {
        this.statistiqueService = statistiqueService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtenir la synthèse KPI et les répartitions par statut, entreprise et filière")
    public ResponseEntity<StatistiquesGlobalesDTO> obtenirStatistiques() {
        StatistiquesGlobales stats = statistiqueService.obtenirStatistiquesGlobales();
        return ResponseEntity.ok(SuiviMapper.toStatistiquesDTO(stats));
    }
}
