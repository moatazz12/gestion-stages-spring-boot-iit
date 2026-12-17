package com.iit.stages.repository;

import com.iit.stages.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository Spring Data JPA pour l'entité {@link Role}.
 */
public interface RoleRepository extends JpaRepository<Role, String> {
}
