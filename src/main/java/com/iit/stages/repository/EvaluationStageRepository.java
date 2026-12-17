package com.iit.stages.repository;

import com.iit.stages.model.EvaluationStage;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository Spring Data JPA pour l'entité {@link EvaluationStage} (relation 1-1 avec {@code Stage}).
 */
public interface EvaluationStageRepository extends JpaRepository<EvaluationStage, Long> {

    Optional<EvaluationStage> findByStageId(Long stageId);

    boolean existsByStageId(Long stageId);
}
