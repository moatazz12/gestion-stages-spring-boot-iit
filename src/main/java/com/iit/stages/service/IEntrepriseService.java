package com.iit.stages.service;

import com.iit.stages.model.Entreprise;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Interface du service métier de gestion des entreprises d'accueil.
 */
public interface IEntrepriseService {

    Page<Entreprise> listerPagines(String motCle, String ville, Pageable pageable);

    List<Entreprise> listerToutes();

    List<String> listerVilles();

    Entreprise trouverParId(Long id);

    Entreprise creer(Entreprise entreprise);

    Entreprise modifier(Long id, Entreprise entreprise);

    void supprimer(Long id);
}
