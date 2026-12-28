package com.iit.stages.controller.mvc;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.DuplicateResourceException;
import com.iit.stages.model.Etudiant;
import com.iit.stages.service.IEtudiantService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Contrôleur MVC public pour la connexion et l'inscription des étudiants (ROLE_ETUDIANT uniquement).
 */
@Controller
public class AuthMvcController {

    private final IEtudiantService etudiantService;

    public AuthMvcController(IEtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    @GetMapping("/login")
    public String afficherLogin(Authentication authentication, HttpServletResponse response) {
        desactiverCacheNavigateur(response);
        if (estAuthentifie(authentication)) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    @GetMapping("/register")
    public String afficherFormulaireInscription(Authentication authentication,
                                                HttpServletResponse response,
                                                Model model) {
        desactiverCacheNavigateur(response);
        if (estAuthentifie(authentication)) {
            return "redirect:/dashboard";
        }
        model.addAttribute("etudiant", new Etudiant());
        return "register";
    }

    private boolean estAuthentifie(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    private void desactiverCacheNavigateur(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
    }

    @PostMapping("/register")
    public String inscrireEtudiant(@Valid @ModelAttribute("etudiant") Etudiant etudiant,
                                   BindingResult result,
                                   Model model) {
        if (etudiant.getMotDePasse() == null || etudiant.getMotDePasse().trim().length() < 6) {
            result.rejectValue("motDePasse", "register.password.min",
                    "Le mot de passe doit contenir au moins 6 caractères");
        }
        if (etudiant.getEmail() != null && !etudiant.getEmail().isBlank()
                && !etudiant.getEmail().trim().toLowerCase().endsWith("@iit.tn")) {
            result.rejectValue("email", "register.email.iit",
                    "Utilisez votre adresse e-mail institutionnelle @iit.tn");
        }

        if (result.hasErrors()) {
            return "register";
        }

        try {
            etudiantService.creer(etudiant);
            return "redirect:/login?registered=true";
        } catch (DuplicateResourceException | BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "register";
        }
    }
}
