import { t } from '../i18n.js';
import {
    closeModal,
    confirmDeleteModal,
    escapeHtml,
    formatApiError,
    formatDate,
    formatDateTime,
    openModal,
    openPdfInNewTab,
    renderMeetingBadge,
    renderObservationCard,
    renderStatusBadge,
    renderStepBadge,
    safeUrl,
    showToast
} from '../ui.js';

/**
 * Espace Étudiant stagiaire :
 * - Bannière synthétique du stage + barre de progression animée
 * - Déclaration d'avancement intuitive (curseur + raccourcis 25/50/75/100% + aide)
 * - Timeline visuelle des 5 étapes avec bouton « Soumettre pour validation » uniquement quand actionnable
 * - Livrables, réunions, observations et évaluation finale
 */
export async function renderEtudiantView(api, container) {
    container.innerHTML = `<div class="text-center py-5 text-body-secondary">${escapeHtml(t('common.loading'))}</div>`;

    let stage;
    try {
        stage = await api.get('/stages/mon-stage');
    } catch (err) {
        if (err.status === 404) {
            container.innerHTML = `
                <div class="card border-0 shadow-sm animate-in">
                    <div class="card-body text-center py-5">
                        <i class="bi bi-mortarboard text-primary fs-1 mb-2 d-block"></i>
                        <h2 class="h5 fw-bold mb-2">${escapeHtml(t('nav.monStage'))}</h2>
                        <p class="text-body-secondary mb-0">${escapeHtml(t('student.noStage'))}</p>
                    </div>
                </div>`;
            return;
        }
        showToast(formatApiError(err), 'danger');
        container.innerHTML = `<div class="alert alert-danger">${escapeHtml(formatApiError(err))}</div>`;
        return;
    }

    const [etapes, reunions, observations, livrables, evaluation] = await Promise.all([
        api.get(`/stages/${stage.id}/etapes`),
        api.get(`/stages/${stage.id}/reunions`),
        api.get(`/stages/${stage.id}/observations`),
        api.get(`/stages/${stage.id}/livrables`),
        api.get(`/stages/${stage.id}/evaluation`)
    ]);

    const stepClass = (statut) => {
        if (statut === 'VALIDEE') return 'step-validated';
        if (statut === 'SOUMISE') return 'step-submitted';
        if (statut === 'A_REVOIR') return 'step-rework';
        if (statut === 'EN_COURS') return 'step-active';
        return '';
    };

    const rowClass = (statut) => {
        if (statut === 'VALIDEE') return 'is-validated';
        if (statut === 'SOUMISE') return 'is-submitted';
        if (statut === 'A_REVOIR') return 'is-rework';
        return '';
    };

    const stepCircleContent = (et) => {
        if (et.statut === 'VALIDEE') return '<i class="bi bi-check-lg"></i>';
        if (et.statut === 'SOUMISE') return '<i class="bi bi-hourglass-split"></i>';
        if (et.statut === 'A_REVOIR') return '<i class="bi bi-arrow-repeat"></i>';
        return escapeHtml(et.ordre);
    };

    const hasSupervisor = Boolean(stage.enseignantId);
    const livList = Array.isArray(livrables) ? livrables : [];
    const stepList = Array.isArray(etapes) ? etapes : [];
    const stepOrderMap = { 1: 'CAHIER_DES_CHARGES', 2: 'RAPPORT_INTERMEDIAIRE', 3: 'CODE_SOURCE', 4: 'RAPPORT_FINAL', 5: 'PRESENTATION' };
    const currentActiveStep = stepList.find((x) => x.statut !== 'VALIDEE');
    const recommendedDeliverableType = stepOrderMap[currentActiveStep?.ordre || 1] || 'CAHIER_DES_CHARGES';

    const stepActionHtml = (et, idx, stepLivs, nextVer, canUpload) => {
        const uploadBtn = canUpload
            ? `<button type="button" class="btn btn-sm btn-outline-primary" data-bs-toggle="collapse" data-bs-target="#csr-upload-step-${et.ordre}">
                   <i class="bi bi-cloud-arrow-up me-1"></i>${escapeHtml(stepLivs.length === 0 ? t('student.addStepDeliverable') : `${t('student.newVersion')} (${nextVer})`)}
               </button>`
            : '';
        if (!hasSupervisor) {
            return `<span class="badge rounded-pill text-bg-light border text-body-secondary px-3 py-2">
                        <i class="bi bi-lock-fill me-1"></i>${escapeHtml(t('student.stepLocked'))}
                    </span>`;
        }
        const prev = idx > 0 ? stepList[idx - 1] : null;
        const prevOk = !prev || prev.statut === 'SOUMISE' || prev.statut === 'VALIDEE';
        if (et.statut === 'A_FAIRE' || et.statut === 'EN_COURS' || et.statut === 'A_REVOIR') {
            if (!prevOk) {
                return `<span class="badge rounded-pill text-bg-light border text-body-secondary px-3 py-2">
                            <i class="bi bi-lock-fill me-1"></i>${escapeHtml(t('student.finishPrev'))}
                        </span>`;
            }
            const submitBtn = stepLivs.length > 0
                ? `<button class="btn btn-sm btn-portal-primary btn-submit-step" data-id="${et.id}">
                       <i class="bi bi-send me-1"></i>${escapeHtml(t('student.submitForValidation'))}
                   </button>`
                : '';
            return `<div class="d-flex flex-wrap align-items-center gap-2">${uploadBtn}${submitBtn}</div>`;
        }
        if (et.statut === 'SOUMISE') {
            return `<div class="d-flex flex-wrap align-items-center gap-2">
                        ${uploadBtn}
                        <span class="badge rounded-pill bg-amber-soft px-3 py-2">
                            <i class="bi bi-hourglass-split me-1"></i>${escapeHtml(t('student.pendingReview'))}
                        </span>
                    </div>`;
        }
        return `<span class="badge rounded-pill bg-emerald-soft px-3 py-2">
                    <i class="bi bi-check-circle-fill me-1"></i>${escapeHtml(t('student.stepValidated'))}
                </span>`;
    };

    const otherLivs = livList.filter((lv) => !lv.type || lv.type === 'AUTRE');

    const renderInlineUploadForm = (et, expectedType, nextVer) => {
        const isDoc = expectedType === 'CAHIER_DES_CHARGES' || expectedType === 'RAPPORT_INTERMEDIAIRE' || expectedType === 'RAPPORT_FINAL';
        const isCode = expectedType === 'CODE_SOURCE';
        const accept = isDoc ? '.pdf,.doc,.docx' : (isCode ? '.zip' : '.pptx,.ppt,.pdf');
        const hint = isDoc ? t('student.fileHintDoc') : (isCode ? t('student.fileHintCode') : t('student.fileHintPres'));
        const placeholder = isCode ? 'https://github.com/...' : 'https://www.canva.com/...';
        return `
            <div class="collapse mt-2 pt-2 border-top" id="csr-upload-step-${et.ordre}">
                <form class="row g-2 align-items-end step-upload-form" data-type="${expectedType}" data-ordre="${et.ordre}">
                    <div class="col-md-4">
                        <label class="form-label small mb-1 fw-semibold">${escapeHtml(t('field.titre'))}</label>
                        <input type="text" name="titre" class="form-control form-control-sm" placeholder="${escapeHtml(`${et.titre} ${nextVer}`)}" required>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label small mb-1 fw-semibold">${escapeHtml(t('student.versionAuto'))}</label>
                        <input type="text" name="version" class="form-control form-control-sm" value="${escapeHtml(nextVer)}">
                    </div>
                    ${isDoc ? `
                        <div class="col-md-4">
                            <label class="form-label small mb-1 fw-semibold">${escapeHtml(t('student.fileLabel'))}</label>
                            <input type="file" name="fichier" class="form-control form-control-sm" accept="${accept}" required>
                        </div>
                    ` : `
                        <div class="col-md-2">
                            <label class="form-label small mb-1 fw-semibold">${escapeHtml(isCode ? 'ZIP' : 'PPTX / PDF')}</label>
                            <input type="file" name="fichier" class="form-control form-control-sm" accept="${accept}">
                        </div>
                        <div class="col-md-2">
                            <label class="form-label small mb-1 fw-semibold">${escapeHtml(t('field.urlLien'))}</label>
                            <input type="url" name="urlLien" class="form-control form-control-sm" placeholder="${placeholder}">
                        </div>
                    `}
                    <div class="col-md-2">
                        <button type="submit" class="btn btn-sm btn-portal-primary w-100">
                            <i class="bi bi-cloud-arrow-up me-1"></i>${escapeHtml(t('action.add'))}
                        </button>
                    </div>
                    <div class="col-12">
                        <div class="form-text small mt-0">${escapeHtml(hint)}</div>
                    </div>
                </form>
            </div>
        `;
    };

    container.innerHTML = `
        <!-- 1. Bannière synthétique du stage -->
        <div class="role-banner animate-in mb-4">
            <div class="d-flex flex-wrap justify-content-between align-items-start gap-3 position-relative">
                <div>
                    <div class="d-flex flex-wrap align-items-center gap-2 mb-2">
                        <span class="role-banner-pill">${escapeHtml(t('nav.monStage'))}</span>
                        ${renderStatusBadge(stage.statut)}
                    </div>
                    <h2 class="h4 fw-bold mb-1">${escapeHtml(stage.titre)}</h2>
                    <p class="banner-subtitle small mb-2">${escapeHtml(stage.description || '')}</p>
                    <div class="banner-subtitle small d-flex flex-wrap gap-3">
                        <span><i class="bi bi-building me-1"></i><strong>${escapeHtml(t('field.entreprise'))} :</strong> ${escapeHtml(stage.entrepriseNom || '-')}</span>
                        <span><i class="bi bi-person-badge me-1"></i><strong>${escapeHtml(t('field.enseignant'))} :</strong> ${escapeHtml(stage.enseignantNomComplet || t('common.unassigned'))}</span>
                        <span><i class="bi bi-calendar3 me-1"></i>${formatDate(stage.dateDebut)} → ${formatDate(stage.dateFin)}</span>
                    </div>
                </div>
                <div class="d-flex flex-wrap align-items-center gap-2">
                    <button type="button" id="btn-student-pdf" class="btn btn-light btn-sm fw-semibold">
                        <i class="bi bi-file-earmark-pdf-fill text-danger me-1"></i>${escapeHtml(t('student.downloadPdf'))}
                    </button>
                    <span class="role-banner-pill fs-6">${stage.pourcentageAvancement}%</span>
                </div>
            </div>
            <div class="mt-3 position-relative">
                <div class="progress portal-progress-lg bg-white bg-opacity-25">
                    <div class="progress-bar bg-success fw-bold" style="width:${stage.pourcentageAvancement}%">${stage.pourcentageAvancement}%</div>
                </div>
            </div>
        </div>

        ${!hasSupervisor ? `
            <div class="alert alert-warning d-flex align-items-start gap-3 animate-in mb-4">
                <i class="bi bi-lock-fill fs-4 mt-1"></i>
                <div>
                    <div class="fw-bold">${escapeHtml(t('student.unassignedTitle'))}</div>
                    <div class="small">${escapeHtml(t('student.unassignedMessage'))}</div>
                </div>
            </div>
        ` : ''}

        <!-- 2. Journal de suivi (progression officielle calculée automatiquement) -->
        <div class="card border-0 shadow-sm mb-4 animate-in delay-1">
            <div class="card-header bg-transparent border-0 pt-3 d-flex justify-content-between align-items-center">
                <span class="fw-semibold">
                    <i class="bi bi-journal-text text-primary me-2"></i>${escapeHtml(t('student.journalTitle'))}
                </span>
                <span class="badge rounded-pill text-bg-primary fs-6 px-3 py-1">${stage.pourcentageAvancement}%</span>
            </div>
            ${hasSupervisor ? `
                <div class="card-body pt-1">
                    <p class="small text-body-secondary mb-3">${escapeHtml(t('student.journalHelp'))}</p>
                    ${stage.derniereDeclarationAvancement ? `
                        <div class="border-start border-4 border-primary bg-light-subtle rounded-end px-3 py-2 mb-3">
                            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-1">
                                <span class="small fw-semibold text-primary">
                                    <i class="bi bi-chat-quote-fill me-1"></i>${escapeHtml(t('teacher.studentNoteTitle'))}
                                </span>
                                ${stage.dateDernierAvancement
                                    ? `<span class="small text-body-secondary"><i class="bi bi-clock me-1"></i>${formatDateTime(stage.dateDernierAvancement)}</span>`
                                    : ''}
                            </div>
                            <div class="small text-body">${escapeHtml(stage.derniereDeclarationAvancement)}</div>
                        </div>
                    ` : ''}
                    <form id="avancement-form" class="row g-2 align-items-center">
                        <input type="hidden" name="pourcentage" value="${stage.pourcentageAvancement}">
                        <div class="col-lg-10">
                            <input type="text" name="commentaire" class="form-control form-control-sm"
                                   value="${escapeHtml(stage.derniereDeclarationAvancement || '')}"
                                   placeholder="${escapeHtml(t('student.lastDeclaration'))}" required>
                        </div>
                        <div class="col-lg-2">
                            <button type="submit" class="btn btn-sm btn-portal-primary w-100">${escapeHtml(t('action.save'))}</button>
                        </div>
                    </form>
                </div>
            ` : `
                <div class="card-body pt-1">
                    <div class="small text-body-secondary d-flex align-items-center gap-2">
                        <i class="bi bi-lock-fill text-warning"></i>
                        <span>${escapeHtml(t('student.unassignedMessage'))}</span>
                    </div>
                </div>
            `}
        </div>

        <!-- 3. Vue unifiée : 5 Étapes de progression & leurs Livrables -->
        <div class="card border-0 shadow-sm mb-4 animate-in delay-2">
            <div class="card-header bg-transparent border-0 pt-3">
                <div class="fw-semibold">
                    <i class="bi bi-diagram-2-fill text-success me-2"></i>${escapeHtml(t('nav.etapesLivrables'))}
                </div>
                <p class="small text-body-secondary mb-0 mt-1">${escapeHtml(t('student.stepsHelp'))}</p>
            </div>
            <div class="card-body pt-2">
                ${(etapes || []).length > 0 ? `
                    <div class="step-timeline mb-3">
                        ${etapes.map((et) => `
                            <div class="step-node ${stepClass(et.statut)}">
                                <div class="step-circle">${stepCircleContent(et)}</div>
                                <div class="step-node-label">${escapeHtml(et.titre)}</div>
                            </div>
                        `).join('')}
                    </div>
                ` : ''}

                ${stepList.map((et, idx) => {
                    const prev = idx > 0 ? stepList[idx - 1] : null;
                    const prevOk = !prev || prev.statut === 'SOUMISE' || prev.statut === 'VALIDEE';
                    const expectedType = stepOrderMap[et.ordre] || 'AUTRE';
                    const stepLivs = livList.filter((lv) => lv.type === expectedType);
                    const nextVer = `v${stepLivs.length + 1}`;
                    const canUpload = hasSupervisor && prevOk && et.statut !== 'VALIDEE';
                    return `
                        <div class="milestone-row mb-3 ${rowClass(et.statut)}">
                            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
                                <div>
                                    <div class="d-flex flex-wrap align-items-center gap-2">
                                        <strong>${et.ordre}. ${escapeHtml(et.titre)}</strong>
                                        ${renderStepBadge(et.statut)}
                                        <span class="badge text-bg-light border text-body small">${escapeHtml(t(`livrableType.${expectedType}`))}</span>
                                    </div>
                                    <div class="small text-body-secondary mt-1">
                                        <i class="bi bi-calendar-event me-1"></i>${escapeHtml(t('field.echeance'))} : ${formatDate(et.dateEcheance)}
                                    </div>
                                </div>
                                <div>${stepActionHtml(et, idx, stepLivs, nextVer, canUpload)}</div>
                            </div>

                            ${et.commentaireValidation ? `
                                <div class="small mt-2 px-2 py-1 rounded border-start border-3 ${et.statut === 'A_REVOIR' ? 'border-danger bg-danger-subtle text-danger-emphasis' : 'border-success bg-light-subtle text-body-secondary'}">
                                    <i class="bi bi-chat-dots me-1"></i>${escapeHtml(et.commentaireValidation)}
                                </div>
                            ` : ''}

                            <div class="mt-2 pt-2 border-top">
                                ${stepLivs.length === 0
                                    ? `<div class="small text-body-secondary fst-italic"><i class="bi bi-inbox me-1"></i>${escapeHtml(t('student.noStepDeliverable'))}</div>`
                                    : `<div class="d-flex flex-column gap-1">
                                        ${stepLivs.map((l) => `
                                            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 py-1 px-2 rounded bg-light-subtle border">
                                                <div class="d-flex flex-wrap align-items-center gap-2 small">
                                                    <span class="badge rounded-pill text-bg-primary">${escapeHtml(l.version || 'v1')}</span>
                                                    <strong>${escapeHtml(l.titre)}</strong>
                                                    ${l.nomFichier
                                                        ? `<button type="button" class="btn btn-link btn-sm p-0 text-success fw-semibold btn-dl-livrable" data-id="${l.id}" data-name="${escapeHtml(l.nomFichier)}">
                                                               <i class="bi bi-paperclip me-1"></i>${escapeHtml(l.nomFichier)}
                                                           </button>`
                                                        : `<a href="${safeUrl(l.urlLien)}" target="_blank" rel="noopener noreferrer" class="text-break">${escapeHtml(l.urlLien)}</a>`}
                                                </div>
                                                ${et.statut !== 'VALIDEE'
                                                    ? `<button type="button" class="btn btn-sm btn-outline-danger py-0 px-2 btn-del-livrable" data-id="${l.id}"><i class="bi bi-trash"></i></button>`
                                                    : ''}
                                            </div>
                                        `).join('')}
                                    </div>`}
                            </div>

                            ${canUpload ? renderInlineUploadForm(et, expectedType, nextVer) : ''}
                        </div>
                    `;
                }).join('')}

                ${otherLivs.length > 0 ? `
                    <div class="mt-3 pt-2 border-top">
                        <div class="small fw-semibold text-body-secondary mb-2">
                            <i class="bi bi-paperclip me-1"></i>${escapeHtml(t('livrableType.AUTRE'))}
                        </div>
                        ${otherLivs.map((l) => `
                            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 py-1 px-2 rounded bg-light-subtle border mb-1">
                                <div class="d-flex flex-wrap align-items-center gap-2 small">
                                    <span class="badge rounded-pill text-bg-secondary">${escapeHtml(l.version || 'v1')}</span>
                                    <strong>${escapeHtml(l.titre)}</strong>
                                    ${l.nomFichier
                                        ? `<button type="button" class="btn btn-link btn-sm p-0 text-success fw-semibold btn-dl-livrable" data-id="${l.id}" data-name="${escapeHtml(l.nomFichier)}">
                                               <i class="bi bi-paperclip me-1"></i>${escapeHtml(l.nomFichier)}
                                           </button>`
                                        : `<a href="${safeUrl(l.urlLien)}" target="_blank" rel="noopener noreferrer" class="text-break">${escapeHtml(l.urlLien)}</a>`}
                                </div>
                                <button type="button" class="btn btn-sm btn-outline-danger py-0 px-2 btn-del-livrable" data-id="${l.id}"><i class="bi bi-trash"></i></button>
                            </div>
                        `).join('')}
                    </div>
                ` : ''}
            </div>
        </div>

        <div class="row g-4 animate-in delay-3">
            <!-- Observations -->
            <div class="col-lg-4">
                <div class="card border-0 shadow-sm h-100">
                    <div class="card-header bg-transparent border-0 pt-3 fw-semibold">
                        <i class="bi bi-chat-left-text-fill text-info me-2"></i>${escapeHtml(t('nav.observations'))}
                    </div>
                    <div class="card-body pt-2">
                        ${!observations || observations.length === 0
                            ? `<p class="text-body-secondary small mb-0">${escapeHtml(t('common.noData'))}</p>`
                            : observations.map((o) => renderObservationCard(o)).join('')}
                    </div>
                </div>
            </div>

            <!-- Réunions -->
            <div class="col-lg-4">
                <div class="card border-0 shadow-sm h-100">
                    <div class="card-header bg-transparent border-0 pt-3 fw-semibold">
                        <i class="bi bi-calendar-event-fill text-warning me-2"></i>${escapeHtml(t('nav.reunions'))}
                    </div>
                    <div class="card-body pt-2">
                        ${!reunions || reunions.length === 0
                            ? `<p class="text-body-secondary small mb-0">${escapeHtml(t('common.noData'))}</p>`
                            : reunions.map((r) => `
                                <div class="milestone-row mb-2">
                                    <div class="d-flex justify-content-between align-items-center">
                                        <strong class="small">${escapeHtml(r.sujet)}</strong>
                                        ${renderMeetingBadge(r.statut)}
                                    </div>
                                    <small class="text-body-secondary">${formatDateTime(r.dateReunion)} • ${escapeHtml(r.lieuOuLien || '-')}</small>
                                </div>
                            `).join('')}
                    </div>
                </div>
            </div>

            <!-- Évaluation -->
            <div class="col-lg-4">
                <div class="card border-0 shadow-sm h-100">
                    <div class="card-header bg-transparent border-0 pt-3 fw-semibold">
                        <i class="bi bi-award-fill text-success me-2"></i>${escapeHtml(t('nav.evaluation'))}
                    </div>
                    <div class="card-body pt-2">
                        ${!evaluation
                            ? `<p class="text-body-secondary small mb-0">${escapeHtml(t('student.noEvaluation'))}</p>`
                            : `<div class="fs-4 fw-bold text-success mb-1">${evaluation.noteEncadrant} / 20</div>
                               <div class="small mb-1">${escapeHtml(evaluation.appreciationFinale || '')}</div>
                               <small class="text-body-secondary">${escapeHtml(t('field.dateSoutenance'))} : ${formatDate(evaluation.dateSoutenance)}</small>`}
                    </div>
                </div>
            </div>
        </div>
    `;

    if (hasSupervisor) {
        document.getElementById('avancement-form').addEventListener('submit', async (ev) => {
            ev.preventDefault();
            const fd = new FormData(ev.target);
            try {
                await api.patch(`/stages/${stage.id}/avancement`, {
                    pourcentage: Number(fd.get('pourcentage')),
                    commentaire: fd.get('commentaire').trim()
                });
                showToast(t('action.updated'), 'success');
                renderEtudiantView(api, container);
            } catch (err) {
                showToast(formatApiError(err), 'danger');
            }
        });
    }

    const stuPdfBtn = document.getElementById('btn-student-pdf');
    if (stuPdfBtn) {
        stuPdfBtn.addEventListener('click', () => openPdfInNewTab(api, stage.id));
    }

    container.querySelectorAll('.btn-submit-step').forEach((btn) => {
        btn.addEventListener('click', async () => {
            btn.disabled = true;
            try {
                await api.patch(`/etapes/${btn.dataset.id}/soumettre`, {});
                showToast(t('action.updated'), 'success');
                renderEtudiantView(api, container);
            } catch (err) {
                btn.disabled = false;
                showToast(formatApiError(err), 'danger');
            }
        });
    });

    container.querySelectorAll('.step-upload-form').forEach((form) => {
        form.addEventListener('submit', async (ev) => {
            ev.preventDefault();
            const fd = new FormData(form);
            const fileInput = form.querySelector('input[type="file"]');
            const selectedFile = fileInput && fileInput.files && fileInput.files[0];
            const type = form.dataset.type || 'AUTRE';
            try {
                if (selectedFile) {
                    const multipart = new FormData();
                    multipart.append('titre', String(fd.get('titre') || '').trim());
                    multipart.append('type', type);
                    multipart.append('version', String(fd.get('version') || '').trim());
                    multipart.append('description', '');
                    multipart.append('fichier', selectedFile);
                    await api.postFormData(`/stages/${stage.id}/livrables/upload`, multipart);
                } else {
                    const url = String(fd.get('urlLien') || '').trim();
                    if (!url) {
                        showToast(t('student.fileHintPres'), 'warning');
                        return;
                    }
                    await api.post(`/stages/${stage.id}/livrables`, {
                        titre: String(fd.get('titre') || '').trim(),
                        version: String(fd.get('version') || '').trim(),
                        type,
                        urlLien: url,
                        description: ''
                    });
                }
                showToast(t('action.saved'), 'success');
                renderEtudiantView(api, container);
            } catch (err) {
                showToast(formatApiError(err), 'danger');
            }
        });
    });

    container.querySelectorAll('.btn-dl-livrable').forEach((btn) => {
        btn.addEventListener('click', async () => {
            try {
                await api.downloadBlob(`/livrables/${btn.dataset.id}/fichier`, btn.dataset.name || 'livrable');
            } catch (err) {
                showToast(formatApiError(err), 'danger');
            }
        });
    });

    container.querySelectorAll('.btn-del-livrable').forEach((btn) => {
        btn.addEventListener('click', () => {
            const item = livList.find((l) => l.id === Number(btn.dataset.id));
            confirmDeleteModal(item?.titre || '', async () => {
                try {
                    await api.del(`/livrables/${btn.dataset.id}`);
                    showToast(t('action.deleted'), 'success');
                    renderEtudiantView(api, container);
                } catch (err) {
                    showToast(formatApiError(err), 'danger');
                }
            });
        });
    });
}
