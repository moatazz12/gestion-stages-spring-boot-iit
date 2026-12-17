package com.iit.stages.repository;

import com.iit.stages.model.Enseignant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository Spring Data JPA pour {@link Enseignant} (Query Methods et recherche paginée JPQL).
 */
public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {

    Optional<Enseignant> findByEmailIgnoreCase(String email);

    Optional<Enseignant> findByMatricule(String matricule);

    boolean existsByMatricule(String matricule);

    boolean existsByMatriculeAndIdNot(String matricule, Long id);

    List<Enseignant> findAllByOrderByNomAscPrenomAsc();

    @Query("SELECT DISTINCT e.specialite FROM Enseignant e WHERE e.specialite IS NOT NULL AND e.specialite <> '' ORDER BY e.specialite ASC")
    List<String> findDistinctSpecialites();

    @Query("""
            SELECT e FROM Enseignant e
            WHERE (:motCle IS NULL OR :motCle = ''
                   OR LOWER(e.nom) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(e.prenom) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(e.email) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(e.matricule) LIKE LOWER(CONCAT('%', :motCle, '%')))
              AND (:specialite IS NULL OR :specialite = '' OR LOWER(e.specialite) = LOWER(:specialite))
            ORDER BY e.nom ASC, e.prenom ASC
            """)
    Page<Enseignant> rechercher(@Param("motCle") String motCle,
                                @Param("specialite") String specialite,
                                Pageable pageable);
}
