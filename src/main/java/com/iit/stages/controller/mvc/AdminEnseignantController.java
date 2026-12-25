package com.iit.stages.controller.mvc;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.DuplicateResourceException;
import com.iit.stages.model.Enseignant;
import com.iit.stages.service.IEnseignantService;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/enseignants")
@PreAuthorize("hasRole('ADMIN')")
public class AdminEnseignantController {

    private final IEnseignantService enseignantService;

    public AdminEnseignantController(IEnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String motCle,
                         @RequestParam(defaultValue = "") String specialite,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "8") int size,
                         Model model) {
        Page<Enseignant> enseignants = enseignantService.listerPagines(
                motCle, specialite, PageRequest.of(page, size, Sort.by("nom").ascending()));
        Map<Long, Long> chargesParEnseignant = new HashMap<>();
        for (Enseignant ens : enseignants.getContent()) {
            chargesParEnseignant.put(ens.getId(), enseignantService.compterStagesActifs(ens.getId()));
        }
        model.addAttribute("enseignants", enseignants);
        model.addAttribute("chargesParEnseignant", chargesParEnseignant);
        model.addAttribute("specialites", enseignantService.listerSpecialites());
        model.addAttribute("motCle", motCle);
        model.addAttribute("specialite", specialite);
        return "admin/enseignants/list";
    }

    @GetMapping("/nouveau")
    public String nouveauForm(Model model) {
        model.addAttribute("enseignant", new Enseignant());
        return "admin/enseignants/form";
    }

    @GetMapping("/{id}/modifier")
    public String modifierForm(@PathVariable Long id, Model model) {
        Enseignant enseignant = enseignantService.trouverParId(id);
        enseignant.setMotDePasse("");
        model.addAttribute("enseignant", enseignant);
        return "admin/enseignants/form";
    }

    @PostMapping("/sauvegarder")
    public String sauvegarder(@Valid @ModelAttribute("enseignant") Enseignant enseignant,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        boolean hasBlockingErrors = false;
        for (FieldError err : result.getFieldErrors()) {
            if ("motDePasse".equals(err.getField()) && enseignant.getId() != null) {
                continue;
            }
            hasBlockingErrors = true;
            break;
        }
        if (hasBlockingErrors || result.hasGlobalErrors()) {
            return "admin/enseignants/form";
        }
        try {
            if (enseignant.getId() == null) {
                enseignantService.creer(enseignant);
            } else {
                enseignantService.modifier(enseignant.getId(), enseignant);
            }
        } catch (DuplicateResourceException | BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/enseignants/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Enseignant enregistré avec succès.");
        return "redirect:/admin/enseignants";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            enseignantService.supprimer(id);
            redirectAttributes.addFlashAttribute("successMessage", "Enseignant supprimé avec succès.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/enseignants";
    }
}
