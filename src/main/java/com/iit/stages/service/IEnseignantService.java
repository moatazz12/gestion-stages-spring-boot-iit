package com.iit.stages.service;

import com.iit.stages.model.Enseignant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Interface du service métier de gestion des enseignants encadrants.
 */
public interface IEnseignantService {

    Page<Enseignant> listerPagines(String motCle, String specialite, Pageable pageable);

    List<Enseignant> listerTous();

    List<String> listerSpecialites();

    Enseignant trouverParId(Long id);

    Enseignant trouverParEmail(String email);

    Enseignant creer(Enseignant enseignant);

    Enseignant modifier(Long id, Enseignant enseignant);

    void supprimer(Long id);

    long compterStagesActifs(Long enseignantId);
}
