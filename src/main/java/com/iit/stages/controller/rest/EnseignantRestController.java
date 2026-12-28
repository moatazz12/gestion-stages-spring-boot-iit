package com.iit.stages.controller.rest;

import com.iit.stages.dto.EnseignantRequestDTO;
import com.iit.stages.dto.EnseignantResponseDTO;
import com.iit.stages.dto.PageResponseDTO;
import com.iit.stages.dto.mapper.UtilisateurMapper;
import com.iit.stages.model.Enseignant;
import com.iit.stages.service.IEnseignantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur REST de gestion des enseignants encadrants (/api/v1/enseignants).
 */
@RestController
@RequestMapping("/api/v1/enseignants")
@Tag(name = "Enseignants", description = "Gestion CRUD paginée des enseignants encadrants")
public class EnseignantRestController {

    private final IEnseignantService enseignantService;

    public EnseignantRestController(IEnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT')")
    @Operation(summary = "Lister les enseignants avec pagination et filtres (mot-clé, spécialité)")
    public ResponseEntity<PageResponseDTO<EnseignantResponseDTO>> lister(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size,
            @RequestParam(required = false) String motCle,
            @RequestParam(required = false) String specialite) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by("nom").ascending().and(Sort.by("prenom").ascending()));
        Page<Enseignant> pageEnseignants = enseignantService.listerPagines(motCle, specialite, pageable);

        List<EnseignantResponseDTO> contenu = new ArrayList<>();
        for (Enseignant enseignant : pageEnseignants.getContent()) {
            int nbStages = (int) enseignantService.compterStagesActifs(enseignant.getId());
            contenu.add(UtilisateurMapper.toEnseignantDTO(enseignant, nbStages));
        }

        return ResponseEntity.ok(UtilisateurMapper.toPageResponse(pageEnseignants, contenu));
    }

    @GetMapping("/specialites")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT')")
    @Operation(summary = "Lister les spécialités distinctes des enseignants")
    public ResponseEntity<List<String>> listerSpecialites() {
        return ResponseEntity.ok(enseignantService.listerSpecialites());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT')")
    @Operation(summary = "Consulter un enseignant par son identifiant")
    public ResponseEntity<EnseignantResponseDTO> trouverParId(@PathVariable Long id) {
        Enseignant enseignant = enseignantService.trouverParId(id);
        int nbStages = (int) enseignantService.compterStagesActifs(enseignant.getId());
        return ResponseEntity.ok(UtilisateurMapper.toEnseignantDTO(enseignant, nbStages));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Créer un nouvel enseignant encadrant")
    public ResponseEntity<EnseignantResponseDTO> creer(@Valid @RequestBody EnseignantRequestDTO request) {
        Enseignant cree = enseignantService.creer(UtilisateurMapper.toEnseignantEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(UtilisateurMapper.toEnseignantDTO(cree, 0));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier un enseignant existant")
    public ResponseEntity<EnseignantResponseDTO> modifier(@PathVariable Long id,
                                                          @Valid @RequestBody EnseignantRequestDTO request) {
        Enseignant modifie = enseignantService.modifier(id, UtilisateurMapper.toEnseignantEntity(request));
        int nbStages = (int) enseignantService.compterStagesActifs(modifie.getId());
        return ResponseEntity.ok(UtilisateurMapper.toEnseignantDTO(modifie, nbStages));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer un enseignant")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        enseignantService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
