package com.iit.stages.controller.mvc;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.DuplicateResourceException;
import com.iit.stages.model.Entreprise;
import com.iit.stages.service.IEntrepriseService;
import jakarta.validation.Valid;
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
@RequestMapping("/admin/entreprises")
@PreAuthorize("hasRole('ADMIN')")
public class AdminEntrepriseController {

    private final IEntrepriseService entrepriseService;

    public AdminEntrepriseController(IEntrepriseService entrepriseService) {
        this.entrepriseService = entrepriseService;
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String motCle,
                         @RequestParam(defaultValue = "") String ville,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "3") int size,
                         Model model) {
        Page<Entreprise> entreprises = entrepriseService.listerPagines(
                motCle, ville, PageRequest.of(page, size, Sort.by("nom").ascending()));
        model.addAttribute("entreprises", entreprises);
        model.addAttribute("villes", entrepriseService.listerVilles());
        model.addAttribute("motCle", motCle);
        model.addAttribute("ville", ville);
        return "admin/entreprises/list";
    }

    @GetMapping("/nouveau")
    public String nouveauForm(Model model) {
        model.addAttribute("entreprise", new Entreprise());
        return "admin/entreprises/form";
    }

    @GetMapping("/{id}/modifier")
    public String modifierForm(@PathVariable Long id, Model model) {
        model.addAttribute("entreprise", entrepriseService.trouverParId(id));
        return "admin/entreprises/form";
    }

    @PostMapping("/sauvegarder")
    public String sauvegarder(@Valid @ModelAttribute("entreprise") Entreprise entreprise,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/entreprises/form";
        }
        try {
            if (entreprise.getId() == null) {
                entrepriseService.creer(entreprise);
            } else {
                entrepriseService.modifier(entreprise.getId(), entreprise);
            }
        } catch (DuplicateResourceException | BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/entreprises/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Entreprise enregistrée avec succès.");
        return "redirect:/admin/entreprises";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            entrepriseService.supprimer(id);
            redirectAttributes.addFlashAttribute("successMessage", "Entreprise supprimée avec succès.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/entreprises";
    }
}
