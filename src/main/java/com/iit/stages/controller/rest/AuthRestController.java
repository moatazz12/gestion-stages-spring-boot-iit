package com.iit.stages.controller.rest;

import com.iit.stages.dto.AuthRequestDTO;
import com.iit.stages.dto.AuthResponseDTO;
import com.iit.stages.dto.EtudiantRequestDTO;
import com.iit.stages.dto.UserInfoDTO;
import com.iit.stages.dto.mapper.UtilisateurMapper;
import com.iit.stages.exception.BusinessException;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Etudiant;
import com.iit.stages.security.JwtUtil;
import com.iit.stages.service.IEnseignantService;
import com.iit.stages.service.IEtudiantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur REST d'authentification Stateless JWT (/api/v1/auth).
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentification", description = "Connexion JWT et profil utilisateur courant")
public class AuthRestController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final IEtudiantService etudiantService;
    private final IEnseignantService enseignantService;

    public AuthRestController(AuthenticationManager authenticationManager,
                              JwtUtil jwtUtil,
                              IEtudiantService etudiantService,
                              IEnseignantService enseignantService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
    }

    @PostMapping("/login")
    @Operation(summary = "Authentifier un utilisateur et retourner un jeton JWT")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody AuthRequestDTO request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getMotDePasse())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtUtil.generateToken(userDetails);
        UserInfoDTO userInfo = buildUserInfo(userDetails.getUsername(), extractRoles(userDetails));

        return ResponseEntity.ok(new AuthResponseDTO(token, jwtUtil.getExpirationMs(), userInfo));
    }

    @PostMapping("/register")
    @Operation(summary = "Inscrire un nouvel étudiant (ROLE_ETUDIANT uniquement) et retourner un jeton JWT")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody EtudiantRequestDTO request) {
        if (request.getMotDePasse() == null || request.getMotDePasse().isBlank()) {
            throw new BusinessException("Le mot de passe est obligatoire (minimum 6 caractères)");
        }
        if (request.getEmail() == null || !request.getEmail().trim().toLowerCase().endsWith("@iit.tn")) {
            throw new BusinessException("Seules les adresses e-mail institutionnelles @iit.tn sont autorisées pour l'inscription étudiant");
        }

        Etudiant etudiant = UtilisateurMapper.toEtudiantEntity(request);
        etudiantService.creer(etudiant);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getMotDePasse())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtUtil.generateToken(userDetails);
        UserInfoDTO userInfo = buildUserInfo(userDetails.getUsername(), extractRoles(userDetails));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponseDTO(token, jwtUtil.getExpirationMs(), userInfo));
    }

    @GetMapping("/me")
    @Operation(summary = "Récupérer le profil de l'utilisateur authentifié")
    public ResponseEntity<UserInfoDTO> me(Authentication authentication) {
        List<String> roles = new ArrayList<>();
        for (GrantedAuthority auth : authentication.getAuthorities()) {
            roles.add(auth.getAuthority());
        }
        return ResponseEntity.ok(buildUserInfo(authentication.getName(), roles));
    }

    private List<String> extractRoles(UserDetails userDetails) {
        List<String> roles = new ArrayList<>();
        for (GrantedAuthority auth : userDetails.getAuthorities()) {
            roles.add(auth.getAuthority());
        }
        return roles;
    }

    private UserInfoDTO buildUserInfo(String email, List<String> roles) {
        if (roles.contains("ROLE_ETUDIANT")) {
            Etudiant etudiant = etudiantService.trouverParEmail(email);
            return new UserInfoDTO(etudiant.getId(), etudiant.getNom(), etudiant.getPrenom(),
                    etudiant.getEmail(), roles);
        }
        if (roles.contains("ROLE_ENSEIGNANT")) {
            Enseignant enseignant = enseignantService.trouverParEmail(email);
            return new UserInfoDTO(enseignant.getId(), enseignant.getNom(), enseignant.getPrenom(),
                    enseignant.getEmail(), roles);
        }
        return new UserInfoDTO(null, "Administrateur", "IIT", email, roles);
    }
}
