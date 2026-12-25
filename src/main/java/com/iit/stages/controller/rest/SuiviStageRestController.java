package com.iit.stages.controller.rest;

import com.iit.stages.dto.EtapeProgressionDTO;
import com.iit.stages.dto.EvaluationStageDTO;
import com.iit.stages.dto.LivrableDTO;
import com.iit.stages.dto.ObservationDTO;
import com.iit.stages.dto.ReunionSuiviDTO;
import com.iit.stages.dto.ValidationEtapeRequestDTO;
import com.iit.stages.dto.mapper.SuiviMapper;
import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.UnauthorizedActionException;
import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.EvaluationStage;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Observation;
import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.TypeLivrable;
import com.iit.stages.service.IStageService;
import com.iit.stages.service.ISuiviStageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * Contrôleur REST dédié au suivi pédagogique d'un stage :
 * étapes de progression, réunions, observations/recommandations, livrables et évaluation finale.
 */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Suivi de Stage", description = "Étapes de progression, réunions, observations, livrables et évaluation finale")
public class SuiviStageRestController {

    private final ISuiviStageService suiviStageService;
    private final IStageService stageService;

    public SuiviStageRestController(ISuiviStageService suiviStageService, IStageService stageService) {
        this.suiviStageService = suiviStageService;
        this.stageService = stageService;
    }

    // =========================================================================
    // 1. Étapes de progression
    // =========================================================================

    @GetMapping("/stages/{stageId}/etapes")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT', 'ETUDIANT')")
    @Operation(summary = "Lister les étapes de progression d'un stage dans l'ordre")
    public ResponseEntity<List<EtapeProgressionDTO>> listerEtapes(@PathVariable Long stageId,
                                                                  Authentication authentication) {
        verifierAccesStage(stageId, authentication);
        List<EtapeProgression> etapes = suiviStageService.listerEtapes(stageId);
        List<EtapeProgressionDTO> resultat = new ArrayList<>();
        for (EtapeProgression etape : etapes) {
            resultat.add(SuiviMapper.toEtapeDTO(etape));
        }
        return ResponseEntity.ok(resultat);
    }

    @PatchMapping("/etapes/{etapeId}/soumettre")
    @PreAuthorize("hasRole('ETUDIANT')")
    @Operation(summary = "Soumettre une étape de progression pour validation par l'encadrant")
    public ResponseEntity<EtapeProgressionDTO> soumettreEtape(@PathVariable Long etapeId,
                                                              Authentication authentication) {
        EtapeProgression soumise = suiviStageService.soumettreEtape(etapeId, authentication.getName());
        return ResponseEntity.ok(SuiviMapper.toEtapeDTO(soumise));
    }

    @PatchMapping("/etapes/{etapeId}/valider")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    @Operation(summary = "Valider (VALIDEE) ou renvoyer (A_REVOIR) une étape avec recalcul automatique du %")
    public ResponseEntity<EtapeProgressionDTO> validerEtape(@PathVariable Long etapeId,
                                                            @Valid @RequestBody ValidationEtapeRequestDTO request,
                                                            Authentication authentication) {
        EtapeProgression validee = suiviStageService.validerEtape(
                etapeId,
                authentication.getName(),
                request.getStatut(),
                request.getCommentaire()
        );
        return ResponseEntity.ok(SuiviMapper.toEtapeDTO(validee));
    }

    // =========================================================================
    // 2. Réunions de suivi
    // =========================================================================

    @GetMapping("/stages/{stageId}/reunions")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT', 'ETUDIANT')")
    @Operation(summary = "Lister les réunions de suivi d'un stage")
    public ResponseEntity<List<ReunionSuiviDTO>> listerReunions(@PathVariable Long stageId,
                                                                Authentication authentication) {
        verifierAccesStage(stageId, authentication);
        List<ReunionSuivi> reunions = suiviStageService.listerReunions(stageId);
        List<ReunionSuiviDTO> resultat = new ArrayList<>();
        for (ReunionSuivi reunion : reunions) {
            resultat.add(SuiviMapper.toReunionDTO(reunion));
        }
        return ResponseEntity.ok(resultat);
    }

    @GetMapping("/reunions/prochaines")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    @Operation(summary = "Lister les prochaines réunions planifiées de l'enseignant connecté")
    public ResponseEntity<List<ReunionSuiviDTO>> listerProchainesReunions(Authentication authentication) {
        List<ReunionSuivi> reunions = suiviStageService.listerProchainesReunionsEnseignant(authentication.getName());
        List<ReunionSuiviDTO> resultat = new ArrayList<>();
        for (ReunionSuivi reunion : reunions) {
            resultat.add(SuiviMapper.toReunionDTO(reunion));
        }
        return ResponseEntity.ok(resultat);
    }

    @PostMapping("/stages/{stageId}/reunions")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    @Operation(summary = "Planifier une nouvelle réunion de suivi pour un stage")
    public ResponseEntity<ReunionSuiviDTO> creerReunion(@PathVariable Long stageId,
                                                        @Valid @RequestBody ReunionSuiviDTO request,
                                                        Authentication authentication) {
        verifierAccesStage(stageId, authentication);
        ReunionSuivi creee = suiviStageService.creerReunion(stageId, SuiviMapper.toReunionEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(SuiviMapper.toReunionDTO(creee));
    }

    @PutMapping("/reunions/{id}")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    @Operation(summary = "Modifier une réunion ou saisir son compte-rendu")
    public ResponseEntity<ReunionSuiviDTO> modifierReunion(@PathVariable Long id,
                                                           @Valid @RequestBody ReunionSuiviDTO request,
                                                           Authentication authentication) {
        verifierReunionEncadree(id, authentication);
        ReunionSuivi modifiee = suiviStageService.modifierReunion(id, SuiviMapper.toReunionEntity(request));
        return ResponseEntity.ok(SuiviMapper.toReunionDTO(modifiee));
    }

    @DeleteMapping("/reunions/{id}")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    @Operation(summary = "Supprimer une réunion de suivi")
    public ResponseEntity<Void> supprimerReunion(@PathVariable Long id, Authentication authentication) {
        verifierReunionEncadree(id, authentication);
        suiviStageService.supprimerReunion(id);
        return ResponseEntity.noContent().build();
    }

    // =========================================================================
    // 3. Observations et recommandations
    // =========================================================================

    @GetMapping("/stages/{stageId}/observations")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT', 'ETUDIANT')")
    @Operation(summary = "Consulter les observations et recommandations d'un stage")
    public ResponseEntity<List<ObservationDTO>> listerObservations(@PathVariable Long stageId,
                                                                   Authentication authentication) {
        verifierAccesStage(stageId, authentication);
        List<Observation> observations = suiviStageService.listerObservations(stageId);
        List<ObservationDTO> resultat = new ArrayList<>();
        for (Observation observation : observations) {
            resultat.add(SuiviMapper.toObservationDTO(observation));
        }
        return ResponseEntity.ok(resultat);
    }

    @PostMapping("/stages/{stageId}/observations")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    @Operation(summary = "Ajouter une observation ou recommandation sur un stage")
    public ResponseEntity<ObservationDTO> ajouterObservation(@PathVariable Long stageId,
                                                             @Valid @RequestBody ObservationDTO request,
                                                             Authentication authentication) {
        verifierAccesStage(stageId, authentication);
        Observation creee = suiviStageService.ajouterObservation(
                stageId,
                authentication.getName(),
                SuiviMapper.toObservationEntity(request)
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(SuiviMapper.toObservationDTO(creee));
    }

    @DeleteMapping("/observations/{id}")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    @Operation(summary = "Supprimer une observation")
    public ResponseEntity<Void> supprimerObservation(@PathVariable Long id, Authentication authentication) {
        verifierObservationEncadree(id, authentication);
        suiviStageService.supprimerObservation(id);
        return ResponseEntity.noContent().build();
    }

    // =========================================================================
    // 4. Livrables
    // =========================================================================

    @GetMapping("/stages/{stageId}/livrables")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT', 'ETUDIANT')")
    @Operation(summary = "Lister les livrables déposés pour un stage")
    public ResponseEntity<List<LivrableDTO>> listerLivrables(@PathVariable Long stageId,
                                                             Authentication authentication) {
        verifierAccesStage(stageId, authentication);
        List<Livrable> livrables = suiviStageService.listerLivrables(stageId);
        List<LivrableDTO> resultat = new ArrayList<>();
        for (Livrable livrable : livrables) {
            resultat.add(SuiviMapper.toLivrableDTO(livrable));
        }
        return ResponseEntity.ok(resultat);
    }

    @PostMapping("/stages/{stageId}/livrables")
    @PreAuthorize("hasRole('ETUDIANT')")
    @Operation(summary = "Déposer un livrable (rapport, dépôt Git, présentation) sur son stage")
    public ResponseEntity<LivrableDTO> deposerLivrable(@PathVariable Long stageId,
                                                       @Valid @RequestBody LivrableDTO request,
                                                       Authentication authentication) {
        String url = request.getUrlLien() != null ? request.getUrlLien().trim() : "";
        String urlLower = url.toLowerCase();
        if (!urlLower.startsWith("http://") && !urlLower.startsWith("https://")) {
            throw new BusinessException("Le lien du livrable doit commencer par http:// ou https://");
        }
        request.setUrlLien(url);
        Livrable depose = suiviStageService.deposerLivrable(
                stageId,
                authentication.getName(),
                SuiviMapper.toLivrableEntity(request)
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(SuiviMapper.toLivrableDTO(depose));
    }

    @PostMapping(value = "/stages/{stageId}/livrables/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ETUDIANT')")
    @Operation(summary = "Déposer un livrable par fichier (PDF, DOC/DOCX, PPT/PPTX, ZIP)")
    public ResponseEntity<LivrableDTO> deposerLivrableFichier(
            @PathVariable Long stageId,
            @RequestParam String titre,
            @RequestParam TypeLivrable type,
            @RequestParam(required = false) String version,
            @RequestParam(required = false) String description,
            @RequestParam("fichier") MultipartFile fichier,
            Authentication authentication) {
        Livrable depose = suiviStageService.deposerLivrableAvecFichier(
                stageId, authentication.getName(), titre, type, version, description, fichier);
        return ResponseEntity.status(HttpStatus.CREATED).body(SuiviMapper.toLivrableDTO(depose));
    }

    @GetMapping("/livrables/{id}/fichier")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT', 'ETUDIANT')")
    @Operation(summary = "Télécharger ou consulter le fichier joint d'un livrable")
    public ResponseEntity<byte[]> telechargerFichierLivrable(@PathVariable Long id,
                                                             Authentication authentication) {
        Livrable livrable = suiviStageService.trouverLivrableParId(id);
        verifierAccesStage(livrable.getStage().getId(), authentication);
        byte[] contenu = suiviStageService.lireFichierLivrable(id);
        String nom = livrable.getNomFichier() != null ? livrable.getNomFichier() : "livrable-" + id;
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nom + "\"")
                .contentType(determinerMediaType(nom))
                .body(contenu);
    }

    @DeleteMapping("/livrables/{id}")
    @PreAuthorize("hasAnyRole('ETUDIANT', 'ADMIN')")
    @Operation(summary = "Supprimer un livrable")
    public ResponseEntity<Void> supprimerLivrable(@PathVariable Long id, Authentication authentication) {
        boolean estAdmin = hasRole(authentication, "ROLE_ADMIN");
        suiviStageService.supprimerLivrable(id, authentication.getName(), estAdmin);
        return ResponseEntity.noContent().build();
    }

    // =========================================================================
    // 5. Évaluation finale (1-1)
    // =========================================================================

    @GetMapping("/stages/{stageId}/evaluation")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT', 'ETUDIANT')")
    @Operation(summary = "Consulter l'évaluation finale d'un stage")
    public ResponseEntity<EvaluationStageDTO> consulterEvaluation(@PathVariable Long stageId,
                                                                  Authentication authentication) {
        Stage stage = verifierAccesStage(stageId, authentication);
        if (stage.getEvaluation() == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(SuiviMapper.toEvaluationDTO(stage.getEvaluation()));
    }

    @PutMapping("/stages/{stageId}/evaluation")
    @PreAuthorize("hasAnyRole('ENSEIGNANT', 'ADMIN')")
    @Operation(summary = "Enregistrer ou mettre à jour l'évaluation finale d'un stage")
    public ResponseEntity<EvaluationStageDTO> enregistrerEvaluation(@PathVariable Long stageId,
                                                                    @Valid @RequestBody EvaluationStageDTO request,
                                                                    Authentication authentication) {
        verifierAccesStage(stageId, authentication);
        EvaluationStage enregistree = suiviStageService.enregistrerEvaluation(
                stageId,
                SuiviMapper.toEvaluationEntity(request)
        );
        return ResponseEntity.ok(SuiviMapper.toEvaluationDTO(enregistree));
    }

    private Stage verifierAccesStage(Long stageId, Authentication authentication) {
        Stage stage = stageService.trouverParId(stageId);
        if (hasRole(authentication, "ROLE_ADMIN")) {
            return stage;
        }
        String email = authentication.getName();
        if (hasRole(authentication, "ROLE_ENSEIGNANT")) {
            if (stage.getEnseignant() != null && stage.getEnseignant().getEmail().equalsIgnoreCase(email)) {
                return stage;
            }
            throw new UnauthorizedActionException("Vous n'êtes pas l'encadrant affecté à ce stage");
        }
        if (hasRole(authentication, "ROLE_ETUDIANT")) {
            if (stage.getEtudiant() != null && stage.getEtudiant().getEmail().equalsIgnoreCase(email)) {
                return stage;
            }
            throw new UnauthorizedActionException("Vous ne pouvez accéder qu'au suivi de votre propre stage");
        }
        throw new UnauthorizedActionException("Accès non autorisé à ce stage");
    }

    private void verifierReunionEncadree(Long reunionId, Authentication authentication) {
        List<Stage> stagesEncadres = stageService.trouverParEnseignantEmail(authentication.getName());
        for (Stage stage : stagesEncadres) {
            List<ReunionSuivi> reunions = suiviStageService.listerReunions(stage.getId());
            for (ReunionSuivi reunion : reunions) {
                if (reunion.getId() != null && reunion.getId().equals(reunionId)) {
                    return;
                }
            }
        }
        throw new UnauthorizedActionException("Vous ne pouvez gérer que les réunions des stages que vous encadrez");
    }

    private void verifierObservationEncadree(Long observationId, Authentication authentication) {
        List<Stage> stagesEncadres = stageService.trouverParEnseignantEmail(authentication.getName());
        for (Stage stage : stagesEncadres) {
            List<Observation> observations = suiviStageService.listerObservations(stage.getId());
            for (Observation observation : observations) {
                if (observation.getId() != null && observation.getId().equals(observationId)) {
                    return;
                }
            }
        }
        throw new UnauthorizedActionException("Vous ne pouvez supprimer que les observations des stages que vous encadrez");
    }

    private boolean hasRole(Authentication authentication, String role) {
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (role.equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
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
