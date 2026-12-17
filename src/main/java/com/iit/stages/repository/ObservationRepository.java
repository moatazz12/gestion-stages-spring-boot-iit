package com.iit.stages.repository;

import com.iit.stages.model.Observation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository Spring Data JPA pour {@link Observation}.
 */
public interface ObservationRepository extends JpaRepository<Observation, Long> {

    List<Observation> findByStageIdOrderByDateCreationDesc(Long stageId);

    long countByStageIdAndImportanteTrue(Long stageId);
}
