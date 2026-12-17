package com.iit.stages.service;

import com.iit.stages.model.Etudiant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Interface du service métier de gestion des étudiants stagiaires.
 */
public interface IEtudiantService {

    Page<Etudiant> listerPagines(String motCle, String filiere, Pageable pageable);

    List<Etudiant> listerTous();

    List<String> listerFilieres();

    Etudiant trouverParId(Long id);

    Etudiant trouverParEmail(String email);

    Etudiant creer(Etudiant etudiant);

    Etudiant modifier(Long id, Etudiant etudiant);

    void supprimer(Long id);
}
