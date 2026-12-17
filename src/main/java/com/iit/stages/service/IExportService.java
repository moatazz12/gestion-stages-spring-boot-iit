package com.iit.stages.service;

import com.iit.stages.model.Stage;
import java.util.List;

/**
 * Interface du service d'exportation des données de stages au format CSV et PDF.
 */
public interface IExportService {

    byte[] exporterStagesCsv(List<Stage> stages);

    byte[] exporterTousLesStagesCsv();

    byte[] exporterFicheStagePdf(Long stageId);
}
