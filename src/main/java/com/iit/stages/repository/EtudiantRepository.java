package com.iit.stages.repository;

import com.iit.stages.model.Etudiant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository Spring Data JPA pour {@link Etudiant} (Query Methods et recherche paginée JPQL).
 */
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    Optional<Etudiant> findByEmailIgnoreCase(String email);

    Optional<Etudiant> findByNumeroCarte(String numeroCarte);

    boolean existsByNumeroCarte(String numeroCarte);

    boolean existsByNumeroCarteAndIdNot(String numeroCarte, Long id);

    List<Etudiant> findAllByOrderByNomAscPrenomAsc();

    @Query("SELECT DISTINCT e.filiere FROM Etudiant e WHERE e.filiere IS NOT NULL AND e.filiere <> '' ORDER BY e.filiere ASC")
    List<String> findDistinctFilieres();

    @Query("""
            SELECT e FROM Etudiant e
            WHERE (:motCle IS NULL OR :motCle = ''
                   OR LOWER(e.nom) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(e.prenom) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(e.email) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(e.numeroCarte) LIKE LOWER(CONCAT('%', :motCle, '%')))
              AND (:filiere IS NULL OR :filiere = '' OR LOWER(e.filiere) = LOWER(:filiere))
            ORDER BY e.nom ASC, e.prenom ASC
            """)
    Page<Etudiant> rechercher(@Param("motCle") String motCle,
                              @Param("filiere") String filiere,
                              Pageable pageable);
}
