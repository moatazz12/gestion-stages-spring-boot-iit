package com.iit.stages.repository;

import com.iit.stages.model.Administrateur;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository Spring Data JPA pour l'entité {@link Administrateur}.
 */
public interface AdministrateurRepository extends JpaRepository<Administrateur, Long> {

    Optional<Administrateur> findByEmailIgnoreCase(String email);
}
