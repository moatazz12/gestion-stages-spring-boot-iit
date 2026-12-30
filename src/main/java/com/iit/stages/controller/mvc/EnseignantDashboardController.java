package com.iit.stages.controller.mvc;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.ResourceNotFoundException;
import com.iit.stages.exception.UnauthorizedActionException;
import com.iit.stages.model.EvaluationStage;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Observation;
import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutEtape;
import com.iit.stages.model.enums.StatutReunion;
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
    private final IExportService exportService;

    public EnseignantDashboardController(IStageService stageService,
                                         ISuiviStageService suiviStageService,
                                         IExportService exportService) {
        this.stageService = stageService;
        this.suiviStageService = suiviStageService;
        this.exportService = exportService;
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
    public String detailStage(@PathVariable Long id, Principal principal, Model model) {
        Stage stage = verifierStageEncadre(id, principal);
        String etudiantNom = stage.getEtudiant() != null
                ? stage.getEtudiant().getNom() + " " + stage.getEtudiant().getPrenom()
                : "-";
        String entrepriseNom = stage.getEntreprise() != null
                ? stage.getEntreprise().getNom()
                : "-";

        List<Livrable> livrables = suiviStageService.listerLivrables(id);
        Map<Integer, TypeLivrable> typeParEtape = construireTypeParEtape();
        Map<Integer, List<Livrable>> livrablesParEtape = grouperLivrablesParEtape(livrables);
        List<Livrable> autresLivrables = filtrerAutresLivrables(livrables);

        model.addAttribute("stage", stage);
        model.addAttribute("etudiantNom", etudiantNom);
        model.addAttribute("entrepriseNom", entrepriseNom);
        model.addAttribute("etapes", suiviStageService.listerEtapes(id));
        model.addAttribute("reunions", suiviStageService.listerReunions(id));
        model.addAttribute("observations", suiviStageService.listerObservations(id));
        model.addAttribute("livrables", livrables);
        model.addAttribute("typeParEtape", typeParEtape);
        model.addAttribute("livrablesParEtape", livrablesParEtape);
        model.addAttribute("autresLivrables", autresLivrables);

        model.addAttribute("nouvelleReunion", new ReunionSuivi());
        model.addAttribute("nouvelleObservation", new Observation());
        model.addAttribute("evaluation", stage.getEvaluation() != null ? stage.getEvaluation() : new EvaluationStage());
        model.addAttribute("statutsReunion", StatutReunion.values());
        return "enseignant/stage-detail";
    }

    @PostMapping("/stages/{stageId}/reunions")
    public String creerReunion(@PathVariable Long stageId,
                               @ModelAttribute ReunionSuivi reunion,
                               Principal principal,
                               RedirectAttributes redirectAttributes) {
        verifierStageEncadre(stageId, principal);
        reunion.setId(null);
        try {
            suiviStageService.creerReunion(stageId, reunion);
            redirectAttributes.addFlashAttribute("successMessage", "Réunion ajoutée avec succès.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/enseignant/stages/" + stageId;
    }

    @PostMapping("/stages/{stageId}/reunions/{reunionId}/statut")
    public String modifierStatutReunion(@PathVariable Long stageId,
                                        @PathVariable Long reunionId,
                                        @RequestParam StatutReunion statut,
                                        @RequestParam(required = false) String compteRendu,
                                        Principal principal,
                                        RedirectAttributes redirectAttributes) {
        verifierStageEncadre(stageId, principal);
        ReunionSuivi existante = trouverReunionDuStage(stageId, reunionId);
        ReunionSuivi maj = new ReunionSuivi();
        maj.setDateReunion(existante.getDateReunion());
        maj.setSujet(existante.getSujet());
        maj.setLieuOuLien(existante.getLieuOuLien());
        maj.setStatut(statut);
        maj.setCompteRendu(compteRendu);
        try {
            suiviStageService.modifierReunion(reunionId, maj);
            redirectAttributes.addFlashAttribute("successMessage", "Réunion mise à jour.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/enseignant/stages/" + stageId;
    }

    @PostMapping("/stages/{stageId}/reunions/{reunionId}/supprimer")
    public String supprimerReunion(@PathVariable Long stageId,
                                   @PathVariable Long reunionId,
                                   Principal principal,
                                   RedirectAttributes redirectAttributes) {
        verifierStageEncadre(stageId, principal);
        trouverReunionDuStage(stageId, reunionId);
        try {
            suiviStageService.supprimerReunion(reunionId);
            redirectAttributes.addFlashAttribute("successMessage", "Réunion supprimée.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/enseignant/stages/" + stageId;
    }

    @PostMapping("/stages/{stageId}/observations")
    public String ajouterObservation(@PathVariable Long stageId,
                                     @ModelAttribute Observation observation,
                                     Principal principal,
                                     RedirectAttributes redirectAttributes) {
        verifierStageEncadre(stageId, principal);
        observation.setId(null);
        try {
            suiviStageService.ajouterObservation(stageId, principal.getName(), observation);
            redirectAttributes.addFlashAttribute("successMessage", "Observation ajoutée.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/enseignant/stages/" + stageId;
    }

    @PostMapping("/stages/{stageId}/observations/{obsId}/supprimer")
    public String supprimerObservation(@PathVariable Long stageId,
                                       @PathVariable Long obsId,
                                       Principal principal,
                                       RedirectAttributes redirectAttributes) {
        verifierStageEncadre(stageId, principal);
        verifierObservationDuStage(stageId, obsId);
        try {
            suiviStageService.supprimerObservation(obsId);
            redirectAttributes.addFlashAttribute("successMessage", "Observation supprimée.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/enseignant/stages/" + stageId;
    }

    @PostMapping("/stages/{stageId}/etapes/{etapeId}/valider")
    public String validerEtape(@PathVariable Long stageId,
                               @PathVariable Long etapeId,
                               @RequestParam StatutEtape statut,
                               @RequestParam(required = false) String commentaire,
                               Principal principal,
                               RedirectAttributes redirectAttributes) {
        verifierStageEncadre(stageId, principal);
        try {
            suiviStageService.validerEtape(etapeId, principal.getName(), statut, commentaire);
            redirectAttributes.addFlashAttribute("successMessage", "Étape mise à jour.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/enseignant/stages/" + stageId;
    }

    @PostMapping("/stages/{stageId}/evaluation")
    public String enregistrerEvaluation(@PathVariable Long stageId,
                                        @ModelAttribute EvaluationStage evaluation,
                                        Principal principal,
                                        RedirectAttributes redirectAttributes) {
        verifierStageEncadre(stageId, principal);
        evaluation.setId(null);
        try {
            suiviStageService.enregistrerEvaluation(stageId, evaluation);
            redirectAttributes.addFlashAttribute("successMessage", "Évaluation enregistrée.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/enseignant/stages/" + stageId;
    }

    @GetMapping("/stages/{id}/pdf")
    public ResponseEntity<byte[]> telechargerFichePdf(@PathVariable Long id,
                                                      @RequestParam(defaultValue = "false") boolean download,
                                                      Principal principal) {
        verifierStageEncadre(id, principal);
        byte[] pdf = exportService.exporterFicheStagePdf(id);
        String filename = exportService.genererNomFichierPdf(id);
        String disposition = download ? "attachment" : "inline";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition + "; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/livrables/{livrableId}/fichier")
    public ResponseEntity<byte[]> telechargerFichierLivrable(@PathVariable Long livrableId,
                                                             Principal principal) {
        Livrable livrable = suiviStageService.trouverLivrableParId(livrableId);
        verifierStageEncadre(livrable.getStage().getId(), principal);
        byte[] contenu = suiviStageService.lireFichierLivrable(livrableId);
        String nom = livrable.getNomFichier() != null ? livrable.getNomFichier() : "livrable-" + livrableId;
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nom + "\"")
                .contentType(determinerMediaType(nom))
                .body(contenu);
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

    private Stage verifierStageEncadre(Long stageId, Principal principal) {
        Stage stage = stageService.trouverParId(stageId);
        if (stage.getEnseignant() == null
                || !stage.getEnseignant().getEmail().equalsIgnoreCase(principal.getName())) {
            throw new UnauthorizedActionException("Vous n'êtes pas l'encadrant affecté à ce stage.");
        }
        return stage;
    }

    private ReunionSuivi trouverReunionDuStage(Long stageId, Long reunionId) {
        List<ReunionSuivi> reunions = suiviStageService.listerReunions(stageId);
        for (ReunionSuivi reunion : reunions) {
            if (reunion.getId() != null && reunion.getId().equals(reunionId)) {
                return reunion;
            }
        }
        throw new ResourceNotFoundException("Réunion de suivi", reunionId);
    }

    private void verifierObservationDuStage(Long stageId, Long obsId) {
        List<Observation> observations = suiviStageService.listerObservations(stageId);
        for (Observation obs : observations) {
            if (obs.getId() != null && obs.getId().equals(obsId)) {
                return;
            }
        }
        throw new ResourceNotFoundException("Observation", obsId);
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
