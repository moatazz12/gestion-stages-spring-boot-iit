package com.iit.stages.controller.mvc;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.DuplicateResourceException;
import com.iit.stages.model.Etudiant;
import com.iit.stages.service.IEtudiantService;
import jakarta.validation.Valid;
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
@RequestMapping("/admin/etudiants")
@PreAuthorize("hasRole('ADMIN')")
public class AdminEtudiantController {

    private final IEtudiantService etudiantService;

    public AdminEtudiantController(IEtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String motCle,
                         @RequestParam(defaultValue = "") String filiere,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "8") int size,
                         Model model) {
        Page<Etudiant> etudiants = etudiantService.listerPagines(
                motCle, filiere, PageRequest.of(page, size, Sort.by("nom").ascending()));
        model.addAttribute("etudiants", etudiants);
        model.addAttribute("filieres", etudiantService.listerFilieres());
        model.addAttribute("motCle", motCle);
        model.addAttribute("filiere", filiere);
        return "admin/etudiants/list";
    }

    @GetMapping("/nouveau")
    public String nouveauForm(Model model) {
        model.addAttribute("etudiant", new Etudiant());
        return "admin/etudiants/form";
    }

    @GetMapping("/{id}/modifier")
    public String modifierForm(@PathVariable Long id, Model model) {
        Etudiant etudiant = etudiantService.trouverParId(id);
        etudiant.setMotDePasse("");
        model.addAttribute("etudiant", etudiant);
        return "admin/etudiants/form";
    }

    @PostMapping("/sauvegarder")
    public String sauvegarder(@Valid @ModelAttribute("etudiant") Etudiant etudiant,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        boolean hasBlockingErrors = false;
        for (FieldError err : result.getFieldErrors()) {
            if ("motDePasse".equals(err.getField()) && etudiant.getId() != null) {
                continue;
            }
            hasBlockingErrors = true;
            break;
        }
        if (hasBlockingErrors || result.hasGlobalErrors()) {
            return "admin/etudiants/form";
        }
        try {
            if (etudiant.getId() == null) {
                etudiantService.creer(etudiant);
            } else {
                etudiantService.modifier(etudiant.getId(), etudiant);
            }
        } catch (DuplicateResourceException | BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/etudiants/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Étudiant enregistré avec succès.");
        return "redirect:/admin/etudiants";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            etudiantService.supprimer(id);
            redirectAttributes.addFlashAttribute("successMessage", "Étudiant supprimé avec succès.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/etudiants";
    }
}
