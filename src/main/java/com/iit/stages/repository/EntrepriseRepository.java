package com.iit.stages.repository;

import com.iit.stages.model.Entreprise;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository Spring Data JPA pour {@link Entreprise} (Query Methods et recherche paginée JPQL).
 */
public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

    Optional<Entreprise> findByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCaseAndIdNot(String nom, Long id);

    List<Entreprise> findAllByOrderByNomAsc();

    @Query("SELECT DISTINCT e.ville FROM Entreprise e WHERE e.ville IS NOT NULL AND e.ville <> '' ORDER BY e.ville ASC")
    List<String> findDistinctVilles();

    @Query("""
            SELECT e FROM Entreprise e
            WHERE (:motCle IS NULL OR :motCle = ''
                   OR LOWER(e.nom) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(e.secteur) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(e.tuteurEntreprise) LIKE LOWER(CONCAT('%', :motCle, '%')))
              AND (:ville IS NULL OR :ville = '' OR LOWER(e.ville) = LOWER(:ville))
            ORDER BY e.nom ASC
            """)
    Page<Entreprise> rechercher(@Param("motCle") String motCle,
                                @Param("ville") String ville,
                                Pageable pageable);
}
