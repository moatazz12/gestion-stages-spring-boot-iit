package com.iit.stages.service;

import com.iit.stages.model.Stage;
import java.util.List;

/**
 * Interface du service d'exportation des données de stages aux formats CSV, Excel (.xlsx) et PDF.
 */
public interface IExportService {

    byte[] exporterStagesCsv(List<Stage> stages);

    byte[] exporterTousLesStagesCsv();

    byte[] exporterStagesExcel(List<Stage> stages);

    byte[] exporterTousLesStagesExcel();

    byte[] exporterFicheStagePdf(Long stageId);

    String genererNomFichierPdf(Long stageId);
}
