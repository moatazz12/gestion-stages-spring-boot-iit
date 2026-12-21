package com.iit.stages.controller.mvc;

import com.iit.stages.model.Livrable;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.TypeLivrable;
import com.iit.stages.service.IExportService;
import com.iit.stages.service.IStageService;
import com.iit.stages.service.ISuiviStageService;
import java.security.Principal;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/etudiant")
@PreAuthorize("hasRole('ETUDIANT')")
public class EtudiantDashboardController {

    private final IStageService stageService;
    private final ISuiviStageService suiviStageService;
    private final IExportService exportService;

    public EtudiantDashboardController(IStageService stageService,
                                       ISuiviStageService suiviStageService,
                                       IExportService exportService) {
        this.stageService = stageService;
        this.suiviStageService = suiviStageService;
        this.exportService = exportService;
    }

    @GetMapping("/dashboard")
    @Transactional(readOnly = true)
    public String dashboard(Principal principal, Model model) {
        Stage stage = stageService.trouverStageActifParEtudiantEmail(principal.getName());
        if (stage != null) {
            String entrepriseNom = stage.getEntreprise() != null ? stage.getEntreprise().getNom() : "-";
            String enseignantNom = stage.getEnseignant() != null
                    ? stage.getEnseignant().getNom() + " " + stage.getEnseignant().getPrenom()
                    : "-";
            model.addAttribute("stage", stage);
            model.addAttribute("entrepriseNom", entrepriseNom);
            model.addAttribute("enseignantNom", enseignantNom);
            model.addAttribute("etapes", suiviStageService.listerEtapes(stage.getId()));
            model.addAttribute("reunions", suiviStageService.listerReunions(stage.getId()));
            model.addAttribute("observations", suiviStageService.listerObservations(stage.getId()));
            model.addAttribute("livrables", suiviStageService.listerLivrables(stage.getId()));
            model.addAttribute("nouveauLivrable", new Livrable());
            model.addAttribute("typesLivrable", TypeLivrable.values());
        }
        return "etudiant/dashboard";
    }

    @GetMapping("/stages/{id}/pdf")
    public ResponseEntity<byte[]> telechargerFichePdf(@PathVariable Long id) {
        byte[] pdf = exportService.exporterFicheStagePdf(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"fiche-stage-" + id + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @PostMapping("/stages/{id}/avancement")
    public String declarerAvancement(@PathVariable Long id,
                                     @RequestParam int pourcentage,
                                     @RequestParam(required = false) String commentaire,
                                     Principal principal,
                                     RedirectAttributes redirectAttributes) {
        stageService.declarerAvancement(id, principal.getName(), pourcentage, commentaire);
        redirectAttributes.addFlashAttribute("successMessage", "Avancement enregistré avec succès.");
        return "redirect:/etudiant/dashboard";
    }

    @PostMapping("/etapes/{etapeId}/soumettre")
    public String soumettreEtape(@PathVariable Long etapeId,
                                 Principal principal,
                                 RedirectAttributes redirectAttributes) {
        suiviStageService.soumettreEtape(etapeId, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Étape soumise pour validation.");
        return "redirect:/etudiant/dashboard";
    }

    @PostMapping("/stages/{id}/livrables")
    public String deposerLivrable(@PathVariable Long id,
                                  @ModelAttribute Livrable livrable,
                                  Principal principal,
                                  RedirectAttributes redirectAttributes) {
        suiviStageService.deposerLivrable(id, principal.getName(), livrable);
        redirectAttributes.addFlashAttribute("successMessage", "Livrable déposé avec succès.");
        return "redirect:/etudiant/dashboard";
    }

    @PostMapping("/livrables/{livrableId}/supprimer")
    public String supprimerLivrable(@PathVariable Long livrableId,
                                    Principal principal,
                                    RedirectAttributes redirectAttributes) {
        suiviStageService.supprimerLivrable(livrableId, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Livrable supprimé.");
        return "redirect:/etudiant/dashboard";
    }
}
