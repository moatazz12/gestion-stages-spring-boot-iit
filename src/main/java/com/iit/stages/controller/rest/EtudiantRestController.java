package com.iit.stages.controller.rest;

import com.iit.stages.dto.EtudiantRequestDTO;
import com.iit.stages.dto.EtudiantResponseDTO;
import com.iit.stages.dto.PageResponseDTO;
import com.iit.stages.dto.mapper.UtilisateurMapper;
import com.iit.stages.model.Etudiant;
import com.iit.stages.service.IEtudiantService;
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
 * Contrôleur REST de gestion des étudiants stagiaires (/api/v1/etudiants).
 */
@RestController
@RequestMapping("/api/v1/etudiants")
@Tag(name = "Étudiants", description = "Gestion CRUD paginée des étudiants stagiaires")
public class EtudiantRestController {

    private final IEtudiantService etudiantService;

    public EtudiantRestController(IEtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT')")
    @Operation(summary = "Lister les étudiants avec pagination et filtres (mot-clé, filière)")
    public ResponseEntity<PageResponseDTO<EtudiantResponseDTO>> lister(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            @RequestParam(required = false) String motCle,
            @RequestParam(required = false) String filiere) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by("nom").ascending().and(Sort.by("prenom").ascending()));
        Page<Etudiant> pageEtudiants = etudiantService.listerPagines(motCle, filiere, pageable);

        List<EtudiantResponseDTO> contenu = new ArrayList<>();
        for (Etudiant etudiant : pageEtudiants.getContent()) {
            contenu.add(UtilisateurMapper.toEtudiantDTO(etudiant));
        }

        return ResponseEntity.ok(UtilisateurMapper.toPageResponse(pageEtudiants, contenu));
    }

    @GetMapping("/filieres")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT')")
    @Operation(summary = "Lister les filières distinctes des étudiants")
    public ResponseEntity<List<String>> listerFilieres() {
        return ResponseEntity.ok(etudiantService.listerFilieres());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT')")
    @Operation(summary = "Consulter un étudiant par son identifiant")
    public ResponseEntity<EtudiantResponseDTO> trouverParId(@PathVariable Long id) {
        Etudiant etudiant = etudiantService.trouverParId(id);
        return ResponseEntity.ok(UtilisateurMapper.toEtudiantDTO(etudiant));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Créer un nouvel étudiant")
    public ResponseEntity<EtudiantResponseDTO> creer(@Valid @RequestBody EtudiantRequestDTO request) {
        Etudiant cree = etudiantService.creer(UtilisateurMapper.toEtudiantEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(UtilisateurMapper.toEtudiantDTO(cree));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier un étudiant existant")
    public ResponseEntity<EtudiantResponseDTO> modifier(@PathVariable Long id,
                                                        @Valid @RequestBody EtudiantRequestDTO request) {
        Etudiant modifie = etudiantService.modifier(id, UtilisateurMapper.toEtudiantEntity(request));
        return ResponseEntity.ok(UtilisateurMapper.toEtudiantDTO(modifie));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer un étudiant")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        etudiantService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
