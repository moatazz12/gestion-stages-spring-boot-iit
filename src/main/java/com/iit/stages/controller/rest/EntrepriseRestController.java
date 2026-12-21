package com.iit.stages.controller.rest;

import com.iit.stages.dto.EntrepriseRequestDTO;
import com.iit.stages.dto.EntrepriseResponseDTO;
import com.iit.stages.dto.PageResponseDTO;
import com.iit.stages.dto.mapper.EntrepriseMapper;
import com.iit.stages.dto.mapper.UtilisateurMapper;
import com.iit.stages.model.Entreprise;
import com.iit.stages.service.IEntrepriseService;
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
 * Contrôleur REST de gestion des entreprises d'accueil (/api/v1/entreprises).
 */
@RestController
@RequestMapping("/api/v1/entreprises")
@Tag(name = "Entreprises", description = "Gestion CRUD paginée des entreprises d'accueil")
public class EntrepriseRestController {

    private final IEntrepriseService entrepriseService;

    public EntrepriseRestController(IEntrepriseService entrepriseService) {
        this.entrepriseService = entrepriseService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lister les entreprises avec pagination et filtres (mot-clé, ville)")
    public ResponseEntity<PageResponseDTO<EntrepriseResponseDTO>> lister(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            @RequestParam(required = false) String motCle,
            @RequestParam(required = false) String ville) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by("nom").ascending());
        Page<Entreprise> pageEntreprises = entrepriseService.listerPagines(motCle, ville, pageable);

        List<EntrepriseResponseDTO> contenu = new ArrayList<>();
        for (Entreprise entreprise : pageEntreprises.getContent()) {
            contenu.add(EntrepriseMapper.toDTO(entreprise));
        }

        return ResponseEntity.ok(UtilisateurMapper.toPageResponse(pageEntreprises, contenu));
    }

    @GetMapping("/villes")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lister les villes distinctes des entreprises")
    public ResponseEntity<List<String>> listerVilles() {
        return ResponseEntity.ok(entrepriseService.listerVilles());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Consulter une entreprise par son identifiant")
    public ResponseEntity<EntrepriseResponseDTO> trouverParId(@PathVariable Long id) {
        Entreprise entreprise = entrepriseService.trouverParId(id);
        return ResponseEntity.ok(EntrepriseMapper.toDTO(entreprise));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Créer une nouvelle entreprise d'accueil")
    public ResponseEntity<EntrepriseResponseDTO> creer(@Valid @RequestBody EntrepriseRequestDTO request) {
        Entreprise creee = entrepriseService.creer(EntrepriseMapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(EntrepriseMapper.toDTO(creee));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier une entreprise existante")
    public ResponseEntity<EntrepriseResponseDTO> modifier(@PathVariable Long id,
                                                          @Valid @RequestBody EntrepriseRequestDTO request) {
        Entreprise modifiee = entrepriseService.modifier(id, EntrepriseMapper.toEntity(request));
        return ResponseEntity.ok(EntrepriseMapper.toDTO(modifiee));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer une entreprise")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        entrepriseService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
