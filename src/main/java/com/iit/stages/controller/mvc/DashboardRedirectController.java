package com.iit.stages.controller.mvc;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardRedirectController {

    @GetMapping({"/", "/dashboard"})
    public String redirectDashboard(Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String role = authority.getAuthority();
            if ("ROLE_ADMIN".equals(role)) {
                return "redirect:/admin/dashboard";
            }
            if ("ROLE_ENSEIGNANT".equals(role)) {
                return "redirect:/enseignant/dashboard";
            }
            if ("ROLE_ETUDIANT".equals(role)) {
                return "redirect:/etudiant/dashboard";
            }
        }
        return "redirect:/login";
    }
}
