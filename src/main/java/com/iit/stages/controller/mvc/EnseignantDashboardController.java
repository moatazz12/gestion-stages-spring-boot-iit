package com.iit.stages.controller.mvc;

import com.iit.stages.model.EvaluationStage;
import com.iit.stages.model.Observation;
import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutEtape;
import com.iit.stages.model.enums.StatutReunion;
import com.iit.stages.service.IStageService;
import com.iit.stages.service.ISuiviStageService;
import java.security.Principal;
import java.util.List;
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
@RequestMapping("/enseignant")
@PreAuthorize("hasRole('ENSEIGNANT')")
public class EnseignantDashboardController {

    private final IStageService stageService;
    private final ISuiviStageService suiviStageService;

    public EnseignantDashboardController(IStageService stageService,
                                         ISuiviStageService suiviStageService) {
        this.stageService = stageService;
        this.suiviStageService = suiviStageService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        String email = principal.getName();
        List<Stage> stages = stageService.trouverParEnseignantEmail(email);
        List<ReunionSuivi> prochainesReunions = suiviStageService.listerProchainesReunionsEnseignant(email);

        model.addAttribute("stages", stages);
        model.addAttribute("prochainesReunions", prochainesReunions);
        return "enseignant/dashboard";
    }

    @GetMapping("/stages/{id}")
    @Transactional(readOnly = true)
    public String detailStage(@PathVariable Long id, Model model) {
        Stage stage = stageService.trouverParId(id);
        String etudiantNom = stage.getEtudiant() != null
                ? stage.getEtudiant().getNom() + " " + stage.getEtudiant().getPrenom()
                : "-";
        String entrepriseNom = stage.getEntreprise() != null
                ? stage.getEntreprise().getNom()
                : "-";

        model.addAttribute("stage", stage);
        model.addAttribute("etudiantNom", etudiantNom);
        model.addAttribute("entrepriseNom", entrepriseNom);
        model.addAttribute("etapes", suiviStageService.listerEtapes(id));
        model.addAttribute("reunions", suiviStageService.listerReunions(id));
        model.addAttribute("observations", suiviStageService.listerObservations(id));
        model.addAttribute("livrables", suiviStageService.listerLivrables(id));

        model.addAttribute("nouvelleReunion", new ReunionSuivi());
        model.addAttribute("nouvelleObservation", new Observation());
        model.addAttribute("evaluation", stage.getEvaluation() != null ? stage.getEvaluation() : new EvaluationStage());
        model.addAttribute("statutsReunion", StatutReunion.values());
        return "enseignant/stage-detail";
    }

    @PostMapping("/stages/{id}/reunions")
    public String creerReunion(@PathVariable Long id,
                               @ModelAttribute ReunionSuivi reunion,
                               RedirectAttributes redirectAttributes) {
        suiviStageService.creerReunion(id, reunion);
        redirectAttributes.addFlashAttribute("successMessage", "Réunion ajoutée avec succès.");
        return "redirect:/enseignant/stages/" + id;
    }

    @PostMapping("/stages/{stageId}/reunions/{reunionId}/statut")
    public String modifierStatutReunion(@PathVariable Long stageId,
                                        @PathVariable Long reunionId,
                                        @RequestParam StatutReunion statut,
                                        @RequestParam(required = false) String compteRendu,
                                        RedirectAttributes redirectAttributes) {
        ReunionSuivi maj = new ReunionSuivi();
        maj.setStatut(statut);
        maj.setCompteRendu(compteRendu);
        suiviStageService.modifierReunion(reunionId, maj);
        redirectAttributes.addFlashAttribute("successMessage", "Réunion mise à jour.");
        return "redirect:/enseignant/stages/" + stageId;
    }

    @PostMapping("/stages/{stageId}/reunions/{reunionId}/supprimer")
    public String supprimerReunion(@PathVariable Long stageId,
                                   @PathVariable Long reunionId,
                                   RedirectAttributes redirectAttributes) {
        suiviStageService.supprimerReunion(reunionId);
        redirectAttributes.addFlashAttribute("successMessage", "Réunion supprimée.");
        return "redirect:/enseignant/stages/" + stageId;
    }

    @PostMapping("/stages/{id}/observations")
    public String ajouterObservation(@PathVariable Long id,
                                     @ModelAttribute Observation observation,
                                     Principal principal,
                                     RedirectAttributes redirectAttributes) {
        suiviStageService.ajouterObservation(id, principal.getName(), observation);
        redirectAttributes.addFlashAttribute("successMessage", "Observation ajoutée.");
        return "redirect:/enseignant/stages/" + id;
    }

    @PostMapping("/stages/{stageId}/observations/{obsId}/supprimer")
    public String supprimerObservation(@PathVariable Long stageId,
                                       @PathVariable Long obsId,
                                       RedirectAttributes redirectAttributes) {
        suiviStageService.supprimerObservation(obsId);
        redirectAttributes.addFlashAttribute("successMessage", "Observation supprimée.");
        return "redirect:/enseignant/stages/" + stageId;
    }

    @PostMapping("/stages/{stageId}/etapes/{etapeId}/valider")
    public String validerEtape(@PathVariable Long stageId,
                               @PathVariable Long etapeId,
                               @RequestParam StatutEtape statut,
                               @RequestParam(required = false) String commentaire,
                               Principal principal,
                               RedirectAttributes redirectAttributes) {
        suiviStageService.validerEtape(etapeId, principal.getName(), statut, commentaire);
        redirectAttributes.addFlashAttribute("successMessage", "Étape mise à jour.");
        return "redirect:/enseignant/stages/" + stageId;
    }

    @PostMapping("/stages/{id}/evaluation")
    public String enregistrerEvaluation(@PathVariable Long id,
                                        @ModelAttribute EvaluationStage evaluation,
                                        RedirectAttributes redirectAttributes) {
        suiviStageService.enregistrerEvaluation(id, evaluation);
        redirectAttributes.addFlashAttribute("successMessage", "Évaluation enregistrée.");
        return "redirect:/enseignant/stages/" + id;
    }
}
