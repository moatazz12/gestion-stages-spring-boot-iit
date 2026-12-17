package com.iit.stages.repository;

import com.iit.stages.model.Livrable;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository Spring Data JPA pour {@link Livrable}.
 */
public interface LivrableRepository extends JpaRepository<Livrable, Long> {

    List<Livrable> findByStageIdOrderByDateDepotDesc(Long stageId);

    long countByStageId(Long stageId);
}
