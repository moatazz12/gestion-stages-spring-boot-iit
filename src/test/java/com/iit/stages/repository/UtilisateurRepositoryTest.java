package com.iit.stages.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.iit.stages.model.Administrateur;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Etudiant;
import com.iit.stages.model.Role;
import com.iit.stages.model.Utilisateur;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Tests de persistance JPA pour la hiérarchie JOINED des utilisateurs et leurs rôles (N-N).
 */
@DataJpaTest
@ActiveProfiles("test")
class UtilisateurRepositoryTest {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private AdministrateurRepository administrateurRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private EntityManager entityManager;

    private Role roleAdmin;
    private Role roleEnseignant;
    private Role roleEtudiant;

    @BeforeEach
    void setUp() {
        roleAdmin = roleRepository.save(new Role("ROLE_ADMIN", "Administrateur pédagogique"));
        roleEnseignant = roleRepository.save(new Role("ROLE_ENSEIGNANT", "Enseignant encadrant"));
        roleEtudiant = roleRepository.save(new Role("ROLE_ETUDIANT", "Étudiant stagiaire"));

        Administrateur admin = new Administrateur(
                "Ben Salah", "Nadia", "admin@iit.tn", "$2a$10$encodedAdminPwd",
                "22000111", "Informatique", "Responsable Stages");
        admin.ajouterRole(roleAdmin);
        administrateurRepository.save(admin);

        Enseignant ens1 = new Enseignant(
                "Zayeni", "Mohamed", "mohamed.zayani@iit.tn", "$2a$10$encodedEnsPwd",
                "22111222", "ENS-001", "Spring & JEE", "Professeur", 12);
        ens1.ajouterRole(roleEnseignant);
        enseignantRepository.save(ens1);

        Enseignant ens2 = new Enseignant(
                "Karray", "Sami", "sami.karray@iit.tn", "$2a$10$encodedEns2Pwd",
                "22333444", "ENS-002", "Data & IA", "Maître Assistant", 8);
        ens2.ajouterRole(roleEnseignant);
        enseignantRepository.save(ens2);

        Etudiant etu1 = new Etudiant(
                "Triki", "Moataz", "moataz.triki@iit.tn", "$2a$10$encodedEtu1Pwd",
                "55111222", "IIT-2026-001", "Génie Logiciel", "3ème année", "2026-2027");
        etu1.ajouterRole(roleEtudiant);
        etudiantRepository.save(etu1);

        Etudiant etu2 = new Etudiant(
                "Rekik", "Melek", "melek.rekik@iit.tn", "$2a$10$encodedEtu2Pwd",
                "55333444", "IIT-2026-002", "Data Science", "3ème année", "2026-2027");
        etu2.ajouterRole(roleEtudiant);
        etudiantRepository.save(etu2);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void testHeritageJoinedEtRolesPolymorphes() {
        Optional<Utilisateur> userAdmin = utilisateurRepository.findByEmailIgnoreCase("ADMIN@IIT.TN");
        Optional<Utilisateur> userEns = utilisateurRepository.findByEmailIgnoreCase("mohamed.zayani@iit.tn");
        Optional<Utilisateur> userEtu = utilisateurRepository.findByEmailIgnoreCase("moataz.triki@iit.tn");

        assertTrue(userAdmin.isPresent());
        assertInstanceOf(Administrateur.class, userAdmin.get());
        assertEquals(1, userAdmin.get().getRoles().size());

        assertTrue(userEns.isPresent());
        assertInstanceOf(Enseignant.class, userEns.get());
        assertEquals("ENS-001", ((Enseignant) userEns.get()).getMatricule());

        assertTrue(userEtu.isPresent());
        assertInstanceOf(Etudiant.class, userEtu.get());
        assertEquals("IIT-2026-001", ((Etudiant) userEtu.get()).getNumeroCarte());

        assertTrue(utilisateurRepository.existsByEmailIgnoreCase("melek.rekik@iit.tn"));
    }

    @Test
    void testRechercheEtudiantsEtFilieres() {
        List<String> filieres = etudiantRepository.findDistinctFilieres();
        assertEquals(List.of("Data Science", "Génie Logiciel"), filieres);

        Page<Etudiant> pageParMotCle = etudiantRepository.rechercher("Moataz", null, PageRequest.of(0, 5));
        assertEquals(1, pageParMotCle.getTotalElements());
        assertEquals("Triki", pageParMotCle.getContent().get(0).getNom());

        Page<Etudiant> pageParFiliere = etudiantRepository.rechercher("", "Data Science", PageRequest.of(0, 5));
        assertEquals(1, pageParFiliere.getTotalElements());
        assertEquals("Rekik", pageParFiliere.getContent().get(0).getNom());
    }

    @Test
    void testRechercheEnseignantsEtSpecialites() {
        List<String> specialites = enseignantRepository.findDistinctSpecialites();
        assertEquals(List.of("Data & IA", "Spring & JEE"), specialites);

        Page<Enseignant> page = enseignantRepository.rechercher("ENS-002", null, PageRequest.of(0, 5));
        assertEquals(1, page.getTotalElements());
        assertEquals("Karray", page.getContent().get(0).getNom());
    }
}
