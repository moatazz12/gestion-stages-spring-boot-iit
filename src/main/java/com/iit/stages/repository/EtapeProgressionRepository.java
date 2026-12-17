package com.iit.stages.repository;

import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.enums.StatutEtape;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository Spring Data JPA pour {@link EtapeProgression}.
 */
public interface EtapeProgressionRepository extends JpaRepository<EtapeProgression, Long> {

    List<EtapeProgression> findByStageIdOrderByOrdreAsc(Long stageId);

    long countByStageId(Long stageId);

    long countByStageIdAndStatut(Long stageId, StatutEtape statut);
}
