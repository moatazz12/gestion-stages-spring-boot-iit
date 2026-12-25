package com.iit.stages.service.impl;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.ResourceNotFoundException;
import com.iit.stages.exception.UnauthorizedActionException;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.EvaluationStage;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Observation;
import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutEtape;
import com.iit.stages.model.enums.StatutReunion;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.model.enums.TypeLivrable;
import com.iit.stages.repository.EnseignantRepository;
import com.iit.stages.repository.EtapeProgressionRepository;
import com.iit.stages.repository.EvaluationStageRepository;
import com.iit.stages.repository.LivrableRepository;
import com.iit.stages.repository.ObservationRepository;
import com.iit.stages.repository.ReunionSuiviRepository;
import com.iit.stages.repository.StageRepository;
import com.iit.stages.service.ISuiviStageService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Implémentation du service de suivi pédagogique des stages.
 */
@Service
@Transactional
public class SuiviStageServiceImpl implements ISuiviStageService {

    private final StageRepository stageRepository;
    private final EtapeProgressionRepository etapeRepository;
    private final ReunionSuiviRepository reunionRepository;
    private final ObservationRepository observationRepository;
    private final LivrableRepository livrableRepository;
    private final EvaluationStageRepository evaluationRepository;
    private final EnseignantRepository enseignantRepository;
    private String uploadDir = "uploads/livrables";

    @Value("${app.upload.livrables-dir:uploads/livrables}")
    public void setUploadDir(String uploadDir) {
        if (uploadDir != null && !uploadDir.isBlank()) {
            this.uploadDir = uploadDir;
        }
    }

    public SuiviStageServiceImpl(StageRepository stageRepository,
                                 EtapeProgressionRepository etapeRepository,
                                 ReunionSuiviRepository reunionRepository,
                                 ObservationRepository observationRepository,
                                 LivrableRepository livrableRepository,
                                 EvaluationStageRepository evaluationRepository,
                                 EnseignantRepository enseignantRepository) {
        this.stageRepository = stageRepository;
        this.etapeRepository = etapeRepository;
        this.reunionRepository = reunionRepository;
        this.observationRepository = observationRepository;
        this.livrableRepository = livrableRepository;
        this.evaluationRepository = evaluationRepository;
        this.enseignantRepository = enseignantRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EtapeProgression> listerEtapes(Long stageId) {
        verifierStageExiste(stageId);
        return etapeRepository.findByStageIdOrderByOrdreAsc(stageId);
    }

    @Override
    public EtapeProgression soumettreEtape(Long etapeId, String etudiantEmail) {
        EtapeProgression etape = etapeRepository.findById(etapeId)
                .orElseThrow(() -> new ResourceNotFoundException("Étape", etapeId));
        Stage stage = etape.getStage();

        if (stage.getEtudiant() == null || !stage.getEtudiant().getEmail().equalsIgnoreCase(etudiantEmail)) {
            throw new UnauthorizedActionException("Vous ne pouvez soumettre que les étapes de votre propre stage");
        }
        if (stage.getEnseignant() == null) {
            throw new BusinessException("Aucun enseignant encadrant n'est encore affecté à ce stage. Veuillez attendre l'affectation par l'administration.");
        }
        List<Livrable> livrables = livrableRepository.findByStageIdOrderByDateDepotDesc(stage.getId());
        if (livrables.isEmpty()) {
            throw new BusinessException("Veuillez déposer au moins un livrable avant de soumettre cette étape pour validation.");
        }
        TypeLivrable typeAttendu = determinerTypeLivrablePourEtape(etape.getOrdre());
        if (typeAttendu != null) {
            boolean trouve = false;
            for (Livrable liv : livrables) {
                if (liv.getType() == typeAttendu) {
                    trouve = true;
                    break;
                }
            }
            if (!trouve) {
                throw new BusinessException(
                        "Veuillez déposer un livrable de type " + libelleTypeLivrable(typeAttendu)
                                + " avant de soumettre l'étape " + etape.getOrdre() + ".");
            }
        }
        if (etape.getOrdre() > 1) {
            List<EtapeProgression> toutes = etapeRepository.findByStageIdOrderByOrdreAsc(stage.getId());
            for (EtapeProgression candidate : toutes) {
                if (candidate.getOrdre() == etape.getOrdre() - 1
                        && candidate.getStatut() != StatutEtape.SOUMISE
                        && candidate.getStatut() != StatutEtape.VALIDEE) {
                    throw new BusinessException("Veuillez d'abord soumettre ou faire valider l'étape précédente.");
                }
            }
        }
        if (etape.getStatut() == StatutEtape.VALIDEE) {
            throw new BusinessException("Cette étape a déjà été validée par l'encadrant");
        }

        etape.setStatut(StatutEtape.SOUMISE);
        if (stage.getStatut() == StatutStage.EN_ATTENTE) {
            stage.setStatut(StatutStage.EN_COURS);
            stageRepository.save(stage);
        }

        return etapeRepository.save(etape);
    }

    @Override
    public EtapeProgression validerEtape(Long etapeId, String enseignantEmail, StatutEtape statut, String commentaire) {
        if (statut != StatutEtape.VALIDEE && statut != StatutEtape.A_REVOIR) {
            throw new BusinessException("Le statut de validation d'une étape doit être VALIDEE ou A_REVOIR");
        }

        EtapeProgression etape = etapeRepository.findById(etapeId)
                .orElseThrow(() -> new ResourceNotFoundException("Étape", etapeId));
        Stage stage = etape.getStage();

        if (stage.getEnseignant() == null || !stage.getEnseignant().getEmail().equalsIgnoreCase(enseignantEmail)) {
            throw new UnauthorizedActionException("Seul l'enseignant encadrant affecté à ce stage peut valider cette étape");
        }
        if (etape.getStatut() != StatutEtape.SOUMISE) {
            throw new BusinessException("Vous ne pouvez évaluer que les étapes déjà soumises par l'étudiant.");
        }

        etape.setStatut(statut);
        etape.setCommentaireValidation(commentaire);
        if (statut == StatutEtape.VALIDEE) {
            etape.setDateValidation(LocalDateTime.now());
        } else {
            etape.setDateValidation(null);
        }
        EtapeProgression enregistree = etapeRepository.save(etape);

        long totalEtapes = etapeRepository.countByStageId(stage.getId());
        if (totalEtapes > 0) {
            long etapesValidees = etapeRepository.countByStageIdAndStatut(stage.getId(), StatutEtape.VALIDEE);
            int pourcentage = (int) Math.round((etapesValidees * 100.0) / totalEtapes);
            stage.setPourcentageAvancement(pourcentage);

            if (pourcentage == 100) {
                stage.setStatut(StatutStage.TERMINE);
            } else if (stage.getStatut() == StatutStage.EN_ATTENTE || stage.getStatut() == StatutStage.TERMINE) {
                stage.setStatut(StatutStage.EN_COURS);
            }
            stageRepository.save(stage);
        }

        return enregistree;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReunionSuivi> listerReunions(Long stageId) {
        verifierStageExiste(stageId);
        return reunionRepository.findByStageIdOrderByDateReunionDesc(stageId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReunionSuivi> listerProchainesReunionsEnseignant(String enseignantEmail) {
        Enseignant enseignant = enseignantRepository.findByEmailIgnoreCase(enseignantEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant introuvable : " + enseignantEmail));
        List<ReunionSuivi> reunions = reunionRepository.findByStageEnseignantIdAndStatutOrderByDateReunionAsc(
                enseignant.getId(), StatutReunion.PLANIFIEE);
        for (ReunionSuivi reunion : reunions) {
            if (reunion.getStage() != null) {
                reunion.getStage().getTitre();
                if (reunion.getStage().getEtudiant() != null) {
                    reunion.getStage().getEtudiant().getNom();
                }
            }
        }
        return reunions;
    }

    @Override
    public ReunionSuivi creerReunion(Long stageId, ReunionSuivi reunion) {
        Stage stage = trouverStage(stageId);
        reunion.setId(null);
        if (reunion.getDateReunion() != null && reunion.getDateReunion().isBefore(LocalDateTime.now().minusMinutes(5))) {
            throw new BusinessException("La date de la réunion doit être aujourd'hui ou dans le futur.");
        }
        if (reunion.getStatut() == null) {
            reunion.setStatut(StatutReunion.PLANIFIEE);
        }
        reunion.setStage(stage);
        return reunionRepository.save(reunion);
    }

    @Override
    public ReunionSuivi modifierReunion(Long reunionId, ReunionSuivi donnees) {
        ReunionSuivi existante = reunionRepository.findById(reunionId)
                .orElseThrow(() -> new ResourceNotFoundException("Réunion de suivi", reunionId));

        if ((existante.getStatut() == StatutReunion.REALISEE || existante.getStatut() == StatutReunion.ANNULEE)
                && donnees.getStatut() == StatutReunion.PLANIFIEE) {
            throw new BusinessException("Une réunion déjà réalisée ou annulée ne peut plus redevenir planifiée.");
        }

        existante.setDateReunion(donnees.getDateReunion());
        existante.setSujet(donnees.getSujet());
        existante.setLieuOuLien(donnees.getLieuOuLien());
        existante.setCompteRendu(donnees.getCompteRendu());
        if (donnees.getStatut() != null) {
            existante.setStatut(donnees.getStatut());
        }

        return reunionRepository.save(existante);
    }

    @Override
    public void supprimerReunion(Long reunionId) {
        ReunionSuivi existante = reunionRepository.findById(reunionId)
                .orElseThrow(() -> new ResourceNotFoundException("Réunion de suivi", reunionId));
        reunionRepository.delete(existante);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Observation> listerObservations(Long stageId) {
        verifierStageExiste(stageId);
        List<Observation> observations = observationRepository.findByStageIdOrderByDateCreationDesc(stageId);
        for (Observation obs : observations) {
            if (obs.getAuteur() != null) {
                obs.getAuteur().getNom();
            }
        }
        return observations;
    }

    @Override
    public Observation ajouterObservation(Long stageId, String enseignantEmail, Observation observation) {
        Stage stage = trouverStage(stageId);
        Enseignant auteur = enseignantRepository.findByEmailIgnoreCase(enseignantEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant introuvable : " + enseignantEmail));

        observation.setId(null);
        observation.setStage(stage);
        observation.setAuteur(auteur);
        return observationRepository.save(observation);
    }

    @Override
    public void supprimerObservation(Long observationId) {
        Observation existante = observationRepository.findById(observationId)
                .orElseThrow(() -> new ResourceNotFoundException("Observation", observationId));
        observationRepository.delete(existante);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Livrable> listerLivrables(Long stageId) {
        verifierStageExiste(stageId);
        return livrableRepository.findByStageIdOrderByDateDepotDesc(stageId);
    }

    @Override
    public Livrable deposerLivrable(Long stageId, String etudiantEmail, Livrable livrable) {
        Stage stage = trouverStage(stageId);
        if (stage.getEtudiant() == null || !stage.getEtudiant().getEmail().equalsIgnoreCase(etudiantEmail)) {
            throw new UnauthorizedActionException("Vous ne pouvez déposer des livrables que sur votre propre stage");
        }
        livrable.setId(null);
        livrable.setStage(stage);
        if (livrable.getVersion() == null || livrable.getVersion().isBlank()) {
            livrable.setVersion(genererVersionSuivante(stageId, livrable.getType()));
        }
        return livrableRepository.save(livrable);
    }

    @Override
    public Livrable deposerLivrableAvecFichier(Long stageId,
                                               String etudiantEmail,
                                               String titre,
                                               TypeLivrable type,
                                               String version,
                                               String description,
                                               MultipartFile fichier) {
        Stage stage = trouverStage(stageId);
        if (stage.getEtudiant() == null || !stage.getEtudiant().getEmail().equalsIgnoreCase(etudiantEmail)) {
            throw new UnauthorizedActionException("Vous ne pouvez déposer des livrables que sur votre propre stage");
        }
        if (fichier == null || fichier.isEmpty()) {
            throw new BusinessException("Veuillez sélectionner un fichier valide à déposer.");
        }
        if (titre == null || titre.isBlank()) {
            throw new BusinessException("Le titre du livrable est obligatoire.");
        }
        TypeLivrable typeEffectif = type != null ? type : TypeLivrable.AUTRE;
        String nomOriginal = fichier.getOriginalFilename() != null ? fichier.getOriginalFilename().trim() : "livrable";
        String nomPropre = Path.of(nomOriginal).getFileName().toString().replaceAll("[^a-zA-Z0-9._-]", "_");
        verifierExtensionPourType(nomPropre, typeEffectif);

        Path dossier = Paths.get(uploadDir != null ? uploadDir : "uploads/livrables");
        String nomStocke = UUID.randomUUID() + "_" + nomPropre;
        Path destination = dossier.resolve(nomStocke);
        try {
            Files.createDirectories(dossier);
            Files.copy(fichier.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new BusinessException("Impossible d'enregistrer le fichier du livrable sur le serveur.");
        }

        Livrable livrable = new Livrable();
        livrable.setTitre(titre.trim());
        livrable.setDescription(description != null ? description.trim() : null);
        livrable.setType(typeEffectif);
        livrable.setVersion((version == null || version.isBlank())
                ? genererVersionSuivante(stageId, typeEffectif)
                : version.trim());
        livrable.setNomFichier(nomPropre);
        livrable.setCheminFichier(destination.toString());
        livrable.setUrlLien("/api/v1/livrables/temp");
        livrable.setStage(stage);

        Livrable sauvegarde = livrableRepository.save(livrable);
        sauvegarde.setUrlLien("/api/v1/livrables/" + sauvegarde.getId() + "/fichier");
        return livrableRepository.save(sauvegarde);
    }

    @Override
    @Transactional(readOnly = true)
    public Livrable trouverLivrableParId(Long livrableId) {
        Livrable livrable = livrableRepository.findById(livrableId)
                .orElseThrow(() -> new ResourceNotFoundException("Livrable", livrableId));
        if (livrable.getStage() != null) {
            livrable.getStage().getId();
            if (livrable.getStage().getEtudiant() != null) {
                livrable.getStage().getEtudiant().getEmail();
            }
            if (livrable.getStage().getEnseignant() != null) {
                livrable.getStage().getEnseignant().getEmail();
            }
        }
        return livrable;
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] lireFichierLivrable(Long livrableId) {
        Livrable livrable = trouverLivrableParId(livrableId);
        if (livrable.getCheminFichier() == null || livrable.getCheminFichier().isBlank()) {
            throw new ResourceNotFoundException("Aucun fichier joint pour ce livrable (#" + livrableId + ")");
        }
        Path chemin = Paths.get(livrable.getCheminFichier());
        if (!Files.exists(chemin)) {
            throw new ResourceNotFoundException("Le fichier du livrable est introuvable sur le serveur");
        }
        try {
            return Files.readAllBytes(chemin);
        } catch (IOException ex) {
            throw new BusinessException("Impossible de lire le fichier du livrable.");
        }
    }

    @Override
    public void supprimerLivrable(Long livrableId, String etudiantEmail) {
        supprimerLivrable(livrableId, etudiantEmail, false);
    }

    @Override
    public void supprimerLivrable(Long livrableId, String demandeurEmail, boolean estAdmin) {
        Livrable existant = livrableRepository.findById(livrableId)
                .orElseThrow(() -> new ResourceNotFoundException("Livrable", livrableId));

        if (!estAdmin) {
            Stage stage = existant.getStage();
            if (stage.getEtudiant() == null || !stage.getEtudiant().getEmail().equalsIgnoreCase(demandeurEmail)) {
                throw new UnauthorizedActionException("Vous ne pouvez supprimer que vos propres livrables");
            }
        }
        if (existant.getCheminFichier() != null && !existant.getCheminFichier().isBlank()) {
            try {
                Files.deleteIfExists(Paths.get(existant.getCheminFichier()));
            } catch (IOException ignored) {
                // La suppression logique reste effectuée même si le fichier n'existe plus
            }
        }
        livrableRepository.delete(existant);
    }

    @Override
    public EvaluationStage enregistrerEvaluation(Long stageId, EvaluationStage donnees) {
        Stage stage = trouverStage(stageId);
        long totalEtapes = etapeRepository.countByStageId(stageId);
        long etapesValidees = etapeRepository.countByStageIdAndStatut(stageId, StatutEtape.VALIDEE);
        if (totalEtapes == 0 || etapesValidees < totalEtapes) {
            throw new BusinessException(
                    "L'évaluation finale est débloquée uniquement lorsque toutes les étapes sont validées (100 %).");
        }
        if (donnees.getNoteEncadrant() != null
                && (donnees.getNoteEncadrant() < 0.0 || donnees.getNoteEncadrant() > 20.0)) {
            throw new BusinessException("La note de l'encadrant doit être comprise entre 0 et 20");
        }
        if (donnees.getDateSoutenance() != null && donnees.getDateSoutenance().isBefore(LocalDate.now().plusDays(7))) {
            throw new BusinessException("La date de soutenance doit être planifiée au minimum 7 jours après aujourd'hui.");
        }

        EvaluationStage evaluation = evaluationRepository.findByStageId(stageId).orElseGet(EvaluationStage::new);
        evaluation.setNoteEncadrant(donnees.getNoteEncadrant());
        evaluation.setAppreciationFinale(donnees.getAppreciationFinale());
        evaluation.setDateSoutenance(donnees.getDateSoutenance());
        evaluation.setValidee(donnees.isValidee());
        evaluation.setStage(stage);

        EvaluationStage enregistree = evaluationRepository.save(evaluation);
        stage.setEvaluation(enregistree);
        if (enregistree.isValidee() && stage.getStatut() != StatutStage.ANNULE) {
            stage.setStatut(StatutStage.TERMINE);
            stageRepository.save(stage);
        }
        return enregistree;
    }

    private Stage trouverStage(Long stageId) {
        return stageRepository.findById(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", stageId));
    }

    private void verifierStageExiste(Long stageId) {
        if (!stageRepository.existsById(stageId)) {
            throw new ResourceNotFoundException("Stage", stageId);
        }
    }

    private String genererVersionSuivante(Long stageId, TypeLivrable type) {
        List<Livrable> existants = livrableRepository.findByStageIdOrderByDateDepotDesc(stageId);
        int count = 0;
        if (existants != null) {
            for (Livrable item : existants) {
                if (item.getType() == type) {
                    count++;
                }
            }
        }
        return "v" + (count + 1);
    }

    private TypeLivrable determinerTypeLivrablePourEtape(int ordre) {
        return switch (ordre) {
            case 1 -> TypeLivrable.CAHIER_DES_CHARGES;
            case 2 -> TypeLivrable.RAPPORT_INTERMEDIAIRE;
            case 3 -> TypeLivrable.CODE_SOURCE;
            case 4 -> TypeLivrable.RAPPORT_FINAL;
            case 5 -> TypeLivrable.PRESENTATION;
            default -> null;
        };
    }

    private String libelleTypeLivrable(TypeLivrable type) {
        return switch (type) {
            case CAHIER_DES_CHARGES -> "Cahier des charges";
            case RAPPORT_INTERMEDIAIRE -> "Rapport intermédiaire";
            case CODE_SOURCE -> "Code source";
            case RAPPORT_FINAL -> "Rapport final";
            case PRESENTATION -> "Présentation";
            case AUTRE -> "Autre";
        };
    }

    private void verifierExtensionPourType(String nomFichier, TypeLivrable type) {
        String lower = nomFichier.toLowerCase(Locale.ROOT);
        boolean valide = switch (type) {
            case CAHIER_DES_CHARGES, RAPPORT_INTERMEDIAIRE, RAPPORT_FINAL ->
                    lower.endsWith(".pdf") || lower.endsWith(".doc") || lower.endsWith(".docx");
            case PRESENTATION ->
                    lower.endsWith(".pptx") || lower.endsWith(".ppt") || lower.endsWith(".pdf");
            case CODE_SOURCE ->
                    lower.endsWith(".zip");
            case AUTRE ->
                    lower.endsWith(".pdf") || lower.endsWith(".doc") || lower.endsWith(".docx")
                            || lower.endsWith(".pptx") || lower.endsWith(".ppt") || lower.endsWith(".zip");
        };
        if (!valide) {
            String attendus = switch (type) {
                case CAHIER_DES_CHARGES, RAPPORT_INTERMEDIAIRE, RAPPORT_FINAL -> ".pdf, .doc, .docx";
                case PRESENTATION -> ".pptx, .ppt, .pdf";
                case CODE_SOURCE -> ".zip";
                case AUTRE -> ".pdf, .doc, .docx, .pptx, .zip";
            };
            throw new BusinessException("Format de fichier non autorisé pour "
                    + libelleTypeLivrable(type) + ". Formats acceptés : " + attendus + ".");
        }
    }
}
