package com.iit.stages.repository;

import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutStage;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository Spring Data JPA pour {@link Stage} (filtres combinés paginés et agrégations statistiques).
 */
public interface StageRepository extends JpaRepository<Stage, Long> {

    List<Stage> findByEtudiantIdOrderByDateDebutDesc(Long etudiantId);

    Page<Stage> findByEnseignantIdOrderByDateDebutDesc(Long enseignantId, Pageable pageable);

    List<Stage> findByEnseignantIdOrderByDateDebutDesc(Long enseignantId);

    List<Stage> findByEnseignantIsNull();

    long countByEnseignantIsNull();

    long countByStatut(StatutStage statut);

    long countByEnseignantIdAndStatutIn(Long enseignantId, Collection<StatutStage> statuts);

    boolean existsByEtudiantId(Long etudiantId);

    boolean existsByEnseignantId(Long enseignantId);

    boolean existsByEntrepriseId(Long entrepriseId);

    @Query("""
            SELECT s FROM Stage s
            JOIN s.etudiant etu
            JOIN s.entreprise ent
            LEFT JOIN s.enseignant ens
            WHERE (:motCle IS NULL OR :motCle = ''
                   OR LOWER(s.titre) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(COALESCE(s.technologies, '')) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(etu.nom) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(etu.prenom) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(ent.nom) LIKE LOWER(CONCAT('%', :motCle, '%')))
              AND (:statut IS NULL OR s.statut = :statut)
              AND (:entrepriseId IS NULL OR ent.id = :entrepriseId)
              AND (:enseignantId IS NULL OR ens.id = :enseignantId)
            ORDER BY s.dateDebut DESC, s.id DESC
            """)
    Page<Stage> rechercher(@Param("motCle") String motCle,
                           @Param("statut") StatutStage statut,
                           @Param("entrepriseId") Long entrepriseId,
                           @Param("enseignantId") Long enseignantId,
                           Pageable pageable);

    @Query("SELECT COALESCE(AVG(s.pourcentageAvancement), 0.0) FROM Stage s")
    Double calculerProgressionMoyenne();

    @Query("SELECT s.statut, COUNT(s) FROM Stage s GROUP BY s.statut")
    List<Object[]> compterStagesParStatut();

    @Query("SELECT s.entreprise.nom, COUNT(s) FROM Stage s GROUP BY s.entreprise.nom ORDER BY COUNT(s) DESC")
    List<Object[]> compterStagesParEntreprise();

    @Query("SELECT s.etudiant.filiere, COUNT(s) FROM Stage s GROUP BY s.etudiant.filiere ORDER BY COUNT(s) DESC")
    List<Object[]> compterStagesParFiliere();
}
