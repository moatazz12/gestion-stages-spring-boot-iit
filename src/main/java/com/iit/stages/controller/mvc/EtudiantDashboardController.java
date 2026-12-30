package com.iit.stages.controller.mvc;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.ResourceNotFoundException;
import com.iit.stages.exception.UnauthorizedActionException;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.TypeLivrable;
import com.iit.stages.service.IExportService;
import com.iit.stages.service.IStageService;
import com.iit.stages.service.ISuiviStageService;
import java.security.Principal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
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
    public String dashboard(Principal principal, Model model) {
        Stage stage = null;
        try {
            stage = stageService.trouverStageActifParEtudiantEmail(principal.getName());
        } catch (ResourceNotFoundException ex) {
            stage = null;
        }
        if (stage != null) {
            String entrepriseNom = stage.getEntreprise() != null ? stage.getEntreprise().getNom() : "-";
            String enseignantNom = stage.getEnseignant() != null
                    ? stage.getEnseignant().getNom() + " " + stage.getEnseignant().getPrenom()
                    : "-";
            List<Livrable> livrables = suiviStageService.listerLivrables(stage.getId());
            Map<Integer, TypeLivrable> typeParEtape = construireTypeParEtape();
            Map<Integer, List<Livrable>> livrablesParEtape = grouperLivrablesParEtape(livrables);
            List<Livrable> autresLivrables = filtrerAutresLivrables(livrables);
            model.addAttribute("stage", stage);
            model.addAttribute("entrepriseNom", entrepriseNom);
            model.addAttribute("enseignantNom", enseignantNom);
            model.addAttribute("etapes", suiviStageService.listerEtapes(stage.getId()));
            model.addAttribute("reunions", suiviStageService.listerReunions(stage.getId()));
            model.addAttribute("observations", suiviStageService.listerObservations(stage.getId()));
            model.addAttribute("livrables", livrables);
            model.addAttribute("typeParEtape", typeParEtape);
            model.addAttribute("livrablesParEtape", livrablesParEtape);
            model.addAttribute("autresLivrables", autresLivrables);
            model.addAttribute("evaluation", stage.getEvaluation());
            model.addAttribute("nouveauLivrable", new Livrable());
            model.addAttribute("typesLivrable", TypeLivrable.values());
        }
        return "etudiant/dashboard";
    }

    @GetMapping("/stages/{id}/pdf")
    public ResponseEntity<byte[]> telechargerFichePdf(@PathVariable Long id,
                                                      @RequestParam(defaultValue = "false") boolean download,
                                                      Principal principal) {
        Stage stage = stageService.trouverParId(id);
        if (stage.getEtudiant() == null
                || !stage.getEtudiant().getEmail().equalsIgnoreCase(principal.getName())) {
            throw new UnauthorizedActionException("Vous ne pouvez télécharger que la fiche PDF de votre propre stage.");
        }
        byte[] pdf = exportService.exporterFicheStagePdf(id);
        String filename = exportService.genererNomFichierPdf(id);
        String disposition = download ? "attachment" : "inline";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition + "; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @PostMapping("/stages/{id}/avancement")
    public String declarerAvancement(@PathVariable Long id,
                                     @RequestParam int pourcentage,
                                     @RequestParam(required = false) String commentaire,
                                     Principal principal,
                                     RedirectAttributes redirectAttributes) {
        try {
            stageService.declarerAvancement(id, principal.getName(), pourcentage, commentaire);
            redirectAttributes.addFlashAttribute("successMessage", "Avancement enregistré avec succès.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/etudiant/dashboard";
    }

    @PostMapping("/etapes/{etapeId}/soumettre")
    public String soumettreEtape(@PathVariable Long etapeId,
                                 Principal principal,
                                 RedirectAttributes redirectAttributes) {
        try {
            suiviStageService.soumettreEtape(etapeId, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Étape soumise pour validation.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/etudiant/dashboard";
    }

    @PostMapping("/stages/{stageId}/livrables")
    public String deposerLivrable(@PathVariable Long stageId,
                                  @ModelAttribute Livrable livrable,
                                  @RequestParam(value = "fichier", required = false) MultipartFile fichier,
                                  Principal principal,
                                  RedirectAttributes redirectAttributes) {
        livrable.setId(null);
        TypeLivrable type = livrable.getType() != null ? livrable.getType() : TypeLivrable.AUTRE;
        try {
            if (fichier != null && !fichier.isEmpty()) {
                suiviStageService.deposerLivrableAvecFichier(
                        stageId, principal.getName(), livrable.getTitre(),
                        type, livrable.getVersion(), livrable.getDescription(), fichier);
                redirectAttributes.addFlashAttribute("successMessage", "Livrable déposé avec succès.");
                return "redirect:/etudiant/dashboard";
            }
            if (type == TypeLivrable.CAHIER_DES_CHARGES
                    || type == TypeLivrable.RAPPORT_INTERMEDIAIRE
                    || type == TypeLivrable.RAPPORT_FINAL) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Pour ce type de document, veuillez joindre un fichier PDF, DOC ou DOCX.");
                return "redirect:/etudiant/dashboard";
            }
            String url = livrable.getUrlLien() != null ? livrable.getUrlLien().trim() : "";
            String urlLower = url.toLowerCase(Locale.ROOT);
            if (url.isEmpty() || (!urlLower.startsWith("http://") && !urlLower.startsWith("https://"))) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Veuillez joindre un fichier ou fournir un lien valide commençant par http:// ou https://.");
                return "redirect:/etudiant/dashboard";
            }
            livrable.setUrlLien(url);
            suiviStageService.deposerLivrable(stageId, principal.getName(), livrable);
            redirectAttributes.addFlashAttribute("successMessage", "Livrable déposé avec succès.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/etudiant/dashboard";
    }

    @GetMapping("/livrables/{livrableId}/fichier")
    public ResponseEntity<byte[]> telechargerFichierLivrable(@PathVariable Long livrableId,
                                                             Principal principal) {
        Livrable livrable = suiviStageService.trouverLivrableParId(livrableId);
        if (livrable.getStage() == null
                || livrable.getStage().getEtudiant() == null
                || !livrable.getStage().getEtudiant().getEmail().equalsIgnoreCase(principal.getName())) {
            throw new UnauthorizedActionException("Vous ne pouvez consulter que les livrables de votre propre stage.");
        }
        byte[] contenu = suiviStageService.lireFichierLivrable(livrableId);
        String nom = livrable.getNomFichier() != null ? livrable.getNomFichier() : "livrable-" + livrableId;
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nom + "\"")
                .contentType(determinerMediaType(nom))
                .body(contenu);
    }

    @PostMapping("/livrables/{livrableId}/supprimer")
    public String supprimerLivrable(@PathVariable Long livrableId,
                                    Principal principal,
                                    RedirectAttributes redirectAttributes) {
        try {
            suiviStageService.supprimerLivrable(livrableId, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Livrable supprimé.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/etudiant/dashboard";
    }

    private Map<Integer, TypeLivrable> construireTypeParEtape() {
        Map<Integer, TypeLivrable> map = new LinkedHashMap<>();
        map.put(1, TypeLivrable.CAHIER_DES_CHARGES);
        map.put(2, TypeLivrable.RAPPORT_INTERMEDIAIRE);
        map.put(3, TypeLivrable.CODE_SOURCE);
        map.put(4, TypeLivrable.RAPPORT_FINAL);
        map.put(5, TypeLivrable.PRESENTATION);
        return map;
    }

    private Map<Integer, List<Livrable>> grouperLivrablesParEtape(List<Livrable> livrables) {
        Map<Integer, List<Livrable>> parEtape = new LinkedHashMap<>();
        for (int i = 1; i <= 5; i++) {
            parEtape.put(i, new ArrayList<>());
        }
        for (Livrable l : livrables) {
            if (l.getType() == TypeLivrable.CAHIER_DES_CHARGES) {
                parEtape.get(1).add(l);
            } else if (l.getType() == TypeLivrable.RAPPORT_INTERMEDIAIRE) {
                parEtape.get(2).add(l);
            } else if (l.getType() == TypeLivrable.CODE_SOURCE) {
                parEtape.get(3).add(l);
            } else if (l.getType() == TypeLivrable.RAPPORT_FINAL) {
                parEtape.get(4).add(l);
            } else if (l.getType() == TypeLivrable.PRESENTATION) {
                parEtape.get(5).add(l);
            }
        }
        return parEtape;
    }

    private List<Livrable> filtrerAutresLivrables(List<Livrable> livrables) {
        List<Livrable> autres = new ArrayList<>();
        for (Livrable l : livrables) {
            if (l.getType() == null || l.getType() == TypeLivrable.AUTRE) {
                autres.add(l);
            }
        }
        return autres;
    }

    private MediaType determinerMediaType(String nomFichier) {
        String lower = nomFichier.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".pdf")) {
            return MediaType.APPLICATION_PDF;
        }
        if (lower.endsWith(".docx")) {
            return MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        }
        if (lower.endsWith(".doc")) {
            return MediaType.parseMediaType("application/msword");
        }
        if (lower.endsWith(".pptx")) {
            return MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.presentationml.presentation");
        }
        if (lower.endsWith(".ppt")) {
            return MediaType.parseMediaType("application/vnd.ms-powerpoint");
        }
        if (lower.endsWith(".zip")) {
            return MediaType.parseMediaType("application/zip");
        }
        return MediaType.APPLICATION_OCTET_STREAM;
    }
}
