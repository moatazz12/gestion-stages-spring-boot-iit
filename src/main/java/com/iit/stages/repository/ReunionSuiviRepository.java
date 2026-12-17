package com.iit.stages.repository;

import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.model.enums.StatutReunion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository Spring Data JPA pour {@link ReunionSuivi}.
 */
public interface ReunionSuiviRepository extends JpaRepository<ReunionSuivi, Long> {

    List<ReunionSuivi> findByStageIdOrderByDateReunionDesc(Long stageId);

    List<ReunionSuivi> findByStageEnseignantIdAndStatutOrderByDateReunionAsc(Long enseignantId, StatutReunion statut);
}
