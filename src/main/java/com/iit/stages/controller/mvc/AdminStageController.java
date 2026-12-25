package com.iit.stages.controller.mvc;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.DuplicateResourceException;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.service.IEnseignantService;
import com.iit.stages.service.IEntrepriseService;
import com.iit.stages.service.IEtudiantService;
import com.iit.stages.service.IStageService;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/stages")
@PreAuthorize("hasRole('ADMIN')")
public class AdminStageController {

    private final IStageService stageService;
    private final IEtudiantService etudiantService;
    private final IEnseignantService enseignantService;
    private final IEntrepriseService entrepriseService;

    public AdminStageController(IStageService stageService,
                                IEtudiantService etudiantService,
                                IEnseignantService enseignantService,
                                IEntrepriseService entrepriseService) {
        this.stageService = stageService;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String motCle,
                         @RequestParam(required = false) StatutStage statut,
                         @RequestParam(required = false) Long entrepriseId,
                         @RequestParam(required = false) Long enseignantId,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "8") int size,
                         Model model) {
        Page<Stage> stages = stageService.listerPagines(
                motCle, statut, entrepriseId, enseignantId,
                PageRequest.of(page, size, Sort.by("dateDebut").descending()));
        List<Enseignant> enseignants = enseignantService.listerTous();
        Map<Long, Long> chargesParEnseignant = new HashMap<>();
        for (Enseignant ens : enseignants) {
            chargesParEnseignant.put(ens.getId(), enseignantService.compterStagesActifs(ens.getId()));
        }
        model.addAttribute("stages", stages);
        model.addAttribute("statuts", StatutStage.values());
        model.addAttribute("etudiants", etudiantService.listerTous());
        model.addAttribute("entreprises", entrepriseService.listerToutes());
        model.addAttribute("enseignants", enseignants);
        model.addAttribute("chargesParEnseignant", chargesParEnseignant);
        model.addAttribute("motCle", motCle);
        model.addAttribute("statut", statut);
        model.addAttribute("entrepriseId", entrepriseId);
        model.addAttribute("enseignantId", enseignantId);
        return "admin/stages/list";
    }

    @GetMapping("/nouveau")
    public String nouveauForm(Model model) {
        model.addAttribute("stage", new Stage());
        chargerListes(model);
        return "admin/stages/form";
    }

    @GetMapping("/{id}/modifier")
    public String modifierForm(@PathVariable Long id, Model model) {
        model.addAttribute("stage", stageService.trouverParId(id));
        chargerListes(model);
        return "admin/stages/form";
    }

    @PostMapping("/sauvegarder")
    public String sauvegarder(@Valid @ModelAttribute("stage") Stage stage,
                              BindingResult result,
                              @RequestParam Long etudiantId,
                              @RequestParam Long entrepriseId,
                              @RequestParam(required = false) Long enseignantId,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (etudiantId != null) {
            stage.setEtudiant(etudiantService.trouverParId(etudiantId));
        }
        if (entrepriseId != null) {
            stage.setEntreprise(entrepriseService.trouverParId(entrepriseId));
        }
        if (enseignantId != null) {
            stage.setEnseignant(enseignantService.trouverParId(enseignantId));
        } else {
            stage.setEnseignant(null);
        }
        if (result.hasErrors()) {
            chargerListes(model);
            return "admin/stages/form";
        }
        try {
            if (stage.getId() == null) {
                stageService.creer(stage);
            } else {
                stageService.modifier(stage.getId(), stage);
            }
        } catch (DuplicateResourceException | BusinessException ex) {
            chargerListes(model);
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/stages/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Stage enregistré avec succès.");
        return "redirect:/admin/stages";
    }

    @PostMapping("/{id}/affecter")
    public String affecterEnseignant(@PathVariable Long id,
                                     @RequestParam Long enseignantId,
                                     RedirectAttributes redirectAttributes) {
        try {
            stageService.affecterEnseignant(id, enseignantId);
            redirectAttributes.addFlashAttribute("successMessage", "Enseignant affecté avec succès.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/stages";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            stageService.supprimer(id);
            redirectAttributes.addFlashAttribute("successMessage", "Stage supprimé avec succès.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/stages";
    }

    private void chargerListes(Model model) {
        model.addAttribute("etudiants", etudiantService.listerTous());
        model.addAttribute("entreprises", entrepriseService.listerToutes());
        model.addAttribute("enseignants", enseignantService.listerTous());
        model.addAttribute("statuts", StatutStage.values());
    }
}
