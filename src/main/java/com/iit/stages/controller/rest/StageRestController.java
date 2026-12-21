package com.iit.stages.controller.rest;

import com.iit.stages.dto.AffectationRequestDTO;
import com.iit.stages.dto.AvancementRequestDTO;
import com.iit.stages.dto.PageResponseDTO;
import com.iit.stages.dto.StageRequestDTO;
import com.iit.stages.dto.StageResponseDTO;
import com.iit.stages.dto.mapper.StageMapper;
import com.iit.stages.dto.mapper.UtilisateurMapper;
import com.iit.stages.exception.UnauthorizedActionException;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.service.IStageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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

/**
 * Contrôleur REST de gestion des stages, affectations et avancement (/api/v1/stages).
 * Supporte la négociation de contenu JSON et XML sur les lectures principales (Atelier 5).
 */
@RestController
@RequestMapping("/api/v1/stages")
@Tag(name = "Stages", description = "Gestion des stages, affectation encadrant, avancement et négociation JSON/XML")
public class StageRestController {

    private final IStageService stageService;

    public StageRestController(IStageService stageService) {
        this.stageService = stageService;
    }

    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Lister les stages paginés avec filtres (JSON ou XML via en-tête Accept)")
    public ResponseEntity<PageResponseDTO<StageResponseDTO>> lister(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            @RequestParam(required = false) String motCle,
            @RequestParam(required = false) StatutStage statut,
            @RequestParam(required = false) Long entrepriseId,
            @RequestParam(required = false) Long enseignantId) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by("dateDebut").descending());
        Page<Stage> pageStages = stageService.listerPagines(motCle, statut, entrepriseId, enseignantId, pageable);

        List<StageResponseDTO> contenu = new ArrayList<>();
        for (Stage stage : pageStages.getContent()) {
            contenu.add(StageMapper.toDTO(stage));
        }

        return ResponseEntity.ok(UtilisateurMapper.toPageResponse(pageStages, contenu));
    }

    @GetMapping("/mes-etudiants")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    @Operation(summary = "Lister les stages des étudiants affectés à l'enseignant connecté")
    public ResponseEntity<List<StageResponseDTO>> mesEtudiants(Authentication authentication) {
        List<Stage> stages = stageService.trouverParEnseignantEmail(authentication.getName());
        List<StageResponseDTO> resultat = new ArrayList<>();
        for (Stage stage : stages) {
            resultat.add(StageMapper.toDTO(stage));
        }
        return ResponseEntity.ok(resultat);
    }

    @GetMapping("/mon-stage")
    @PreAuthorize("hasRole('ETUDIANT')")
    @Operation(summary = "Consulter le stage actif de l'étudiant connecté")
    public ResponseEntity<StageResponseDTO> monStage(Authentication authentication) {
        Stage stage = stageService.trouverStageActifParEtudiantEmail(authentication.getName());
        return ResponseEntity.ok(StageMapper.toDTO(stage));
    }

    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT', 'ETUDIANT')")
    @Operation(summary = "Consulter le détail d'un stage (JSON ou XML via en-tête Accept)")
    public ResponseEntity<StageResponseDTO> trouverParId(@PathVariable Long id, Authentication authentication) {
        Stage stage = stageService.trouverParId(id);
        verifierAccesStage(stage, authentication);
        return ResponseEntity.ok(StageMapper.toDTO(stage));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Créer un stage (génère automatiquement les 5 étapes de progression)")
    public ResponseEntity<StageResponseDTO> creer(@Valid @RequestBody StageRequestDTO request) {
        Stage cree = stageService.creer(StageMapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(StageMapper.toDTO(cree));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier un stage existant")
    public ResponseEntity<StageResponseDTO> modifier(@PathVariable Long id,
                                                     @Valid @RequestBody StageRequestDTO request) {
        Stage modifie = stageService.modifier(id, StageMapper.toEntity(request));
        return ResponseEntity.ok(StageMapper.toDTO(modifie));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer un stage")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        stageService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/affectation")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Affecter un enseignant encadrant à un stage")
    public ResponseEntity<StageResponseDTO> affecterEnseignant(@PathVariable Long id,
                                                               @Valid @RequestBody AffectationRequestDTO request) {
        Stage affecte = stageService.affecterEnseignant(id, request.getEnseignantId());
        return ResponseEntity.ok(StageMapper.toDTO(affecte));
    }

    @PatchMapping("/{id}/avancement")
    @PreAuthorize("hasRole('ETUDIANT')")
    @Operation(summary = "Déclarer l'avancement du stage par l'étudiant concerné")
    public ResponseEntity<StageResponseDTO> declarerAvancement(@PathVariable Long id,
                                                               @Valid @RequestBody AvancementRequestDTO request,
                                                               Authentication authentication) {
        Stage misAJour = stageService.declarerAvancement(
                id,
                authentication.getName(),
                request.getPourcentage(),
                request.getCommentaire()
        );
        return ResponseEntity.ok(StageMapper.toDTO(misAJour));
    }

    private void verifierAccesStage(Stage stage, Authentication authentication) {
        if (hasRole(authentication, "ROLE_ADMIN")) {
            return;
        }
        String email = authentication.getName();
        if (hasRole(authentication, "ROLE_ENSEIGNANT")) {
            if (stage.getEnseignant() != null && stage.getEnseignant().getEmail().equalsIgnoreCase(email)) {
                return;
            }
            throw new UnauthorizedActionException("Vous n'êtes pas l'encadrant affecté à ce stage");
        }
        if (hasRole(authentication, "ROLE_ETUDIANT")) {
            if (stage.getEtudiant() != null && stage.getEtudiant().getEmail().equalsIgnoreCase(email)) {
                return;
            }
            throw new UnauthorizedActionException("Vous ne pouvez consulter que votre propre stage");
        }
        throw new UnauthorizedActionException("Accès non autorisé à ce stage");
    }

    private boolean hasRole(Authentication authentication, String role) {
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (role.equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }
}
