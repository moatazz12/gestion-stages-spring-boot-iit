package com.iit.stages.controller.mvc;

import com.iit.stages.service.IExportService;
import com.iit.stages.service.IStatistiqueService;
import com.iit.stages.service.StatistiquesGlobales;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    private final IStatistiqueService statistiqueService;
    private final IExportService exportService;

    public AdminDashboardController(IStatistiqueService statistiqueService,
                                    IExportService exportService) {
        this.statistiqueService = statistiqueService;
        this.exportService = exportService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        StatistiquesGlobales stats = statistiqueService.obtenirStatistiquesGlobales();
        model.addAttribute("stats", stats);
        return "admin/dashboard";
    }

    @GetMapping("/exports/stages.csv")
    public ResponseEntity<byte[]> exportStagesCsv() {
        byte[] csv = exportService.exporterTousLesStagesCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"stages.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv);
    }

    @GetMapping("/exports/stages.xlsx")
    public ResponseEntity<byte[]> exportStagesExcel() {
        byte[] xlsx = exportService.exporterTousLesStagesExcel();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"stages-iit.xlsx\"")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(xlsx);
    }

    @GetMapping("/exports/stages/{id}/pdf")
    public ResponseEntity<byte[]> exportFicheStagePdf(@PathVariable Long id,
                                                      @RequestParam(defaultValue = "false") boolean download) {
        byte[] pdf = exportService.exporterFicheStagePdf(id);
        String filename = exportService.genererNomFichierPdf(id);
        String disposition = download ? "attachment" : "inline";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition + "; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
