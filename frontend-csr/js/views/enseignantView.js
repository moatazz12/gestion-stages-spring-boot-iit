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
 * Espace Enseignant encadrant :
 * - Liste des stagiaires affectés (/api/v1/stages/mes-etudiants) & prochaines réunions
 * - Fiche de suivi complète : étapes (validation), réunions (CRUD), observations, livrables, évaluation finale
 */
export async function renderEnseignantTab(api, container, tab) {
    container.innerHTML = `<div class="text-center py-5 text-body-secondary">${escapeHtml(t('common.loading'))}</div>`;
    try {
        if (tab === 'reunions') {
            await renderProchainesReunions(api, container);
        } else {
            await renderMesStagiaires(api, container);
        }
    } catch (err) {
        showToast(formatApiError(err), 'danger');
        container.innerHTML = `<div class="alert alert-danger">${escapeHtml(formatApiError(err))}</div>`;
    }
}

async function renderProchainesReunions(api, container) {
    const reunions = await api.get('/reunions/prochaines');
    container.innerHTML = `
        <div class="card border-0 shadow-sm">
            <div class="card-body">
                <h2 class="h5 mb-3"><i class="bi bi-calendar-event-fill text-primary me-2"></i>${escapeHtml(t('teacher.upcomingMeetings'))}</h2>
                ${!reunions || reunions.length === 0
                    ? `<p class="text-body-secondary mb-0">${escapeHtml(t('teacher.noUpcomingMeetings'))}</p>`
                    : `<div class="list-group">
                        ${reunions.map((r) => `
                            <div class="list-group-item d-flex justify-content-between align-items-center flex-wrap gap-2">
                                <div>
                                    <div class="fw-semibold">${escapeHtml(r.sujet)}</div>
                                    <small class="text-body-secondary">${formatDateTime(r.dateReunion)} — ${escapeHtml(r.lieuOuLien || '-')}</small>
                                </div>
                                ${renderMeetingBadge(r.statut)}
                            </div>
                        `).join('')}
                    </div>`}
            </div>
        </div>
    `;
}

async function renderMesStagiaires(api, container) {
    const [stages, reunions] = await Promise.all([
        api.get('/stages/mes-etudiants'),
        api.get('/reunions/prochaines')
    ]);
    const list = stages || [];
    const upcoming = reunions || [];
    const avgProgress = list.length === 0
        ? 0
        : Math.round(list.reduce((sum, s) => sum + (Number(s.pourcentageAvancement) || 0), 0) / list.length);

    container.innerHTML = `
        <div class="role-banner animate-in mb-4">
            <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 position-relative">
                <div>
                    <h2 class="h4 fw-bold mb-1">${escapeHtml(t('nav.mesEtudiants'))}</h2>
                    <p class="banner-subtitle small mb-0">${escapeHtml(t('teacher.dashboardSubtitle'))}</p>
                </div>
                <span class="role-banner-pill">
                    <i class="bi bi-people-fill me-1"></i>${list.length} ${escapeHtml(t('teacher.kpiInterns'))}
                </span>
            </div>
        </div>

        <div class="row g-3 mb-4">
            <div class="col-md-4 animate-in delay-1">
                <div class="card kpi-card border-0 shadow-sm h-100">
                    <div class="card-body d-flex align-items-center gap-3">
                        <span class="kpi-icon text-bg-primary bg-opacity-75"><i class="bi bi-people-fill"></i></span>
                        <div>
                            <div class="fs-4 fw-bold mb-0">${list.length}</div>
                            <div class="small text-body-secondary">${escapeHtml(t('teacher.kpiInterns'))}</div>
                        </div>
                    </div>
                </div>
            </div>
            <div class="col-md-4 animate-in delay-2">
                <div class="card kpi-card border-0 shadow-sm h-100">
                    <div class="card-body d-flex align-items-center gap-3">
                        <span class="kpi-icon text-bg-success bg-opacity-75"><i class="bi bi-graph-up-arrow"></i></span>
                        <div>
                            <div class="fs-4 fw-bold mb-0">${avgProgress} %</div>
                            <div class="small text-body-secondary">${escapeHtml(t('teacher.kpiAvgProgress'))}</div>
                        </div>
                    </div>
                </div>
            </div>
            <div class="col-md-4 animate-in delay-3">
                <div class="card kpi-card border-0 shadow-sm h-100">
                    <div class="card-body d-flex align-items-center gap-3">
                        <span class="kpi-icon text-bg-warning bg-opacity-75"><i class="bi bi-calendar-event-fill"></i></span>
                        <div>
                            <div class="fs-4 fw-bold mb-0">${upcoming.length}</div>
                            <div class="small text-body-secondary">${escapeHtml(t('teacher.kpiUpcoming'))}</div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <div class="card border-0 shadow-sm animate-in delay-2">
            <div class="card-body">
                <h3 class="h6 fw-semibold mb-3"><i class="bi bi-mortarboard-fill text-primary me-2"></i>${escapeHtml(t('nav.mesEtudiants'))}</h3>
                ${list.length === 0
                    ? `<div class="alert alert-info mb-0">${escapeHtml(t('teacher.noAssignedStages'))}</div>`
                    : `<div class="row g-3">
                        ${list.map((s) => `
                            <div class="col-md-6">
                                <div class="milestone-row h-100 d-flex flex-column justify-content-between">
                                    <div>
                                        <div class="d-flex justify-content-between align-items-start gap-2 mb-2">
                                            <h4 class="h6 fw-bold mb-0">${escapeHtml(s.titre)}</h4>
                                            ${renderStatusBadge(s.statut)}
                                        </div>
                                        <p class="small text-body-secondary mb-2">
                                            <i class="bi bi-person me-1"></i><strong>${escapeHtml(s.etudiantNomComplet || '-')}</strong>
                                            (${escapeHtml(s.etudiantFiliere || '-')})<br>
                                            <i class="bi bi-building me-1"></i>${escapeHtml(s.entrepriseNom || '-')}
                                        </p>
                                        ${s.derniereDeclarationAvancement ? `
                                            <div class="small text-body border-start border-3 border-primary ps-2 mb-2 text-truncate" title="${escapeHtml(s.derniereDeclarationAvancement)}">
                                                <i class="bi bi-chat-quote text-primary me-1"></i>${escapeHtml(s.derniereDeclarationAvancement)}
                                            </div>
                                        ` : ''}
                                        <div class="progress portal-progress-lg mb-3">
                                            <div class="progress-bar portal-progress-bar" style="width:${s.pourcentageAvancement}%">${s.pourcentageAvancement}%</div>
                                        </div>
                                    </div>
                                    <button class="btn btn-sm btn-portal-primary btn-open-suivi" data-id="${s.id}">
                                        <i class="bi bi-clipboard2-check me-1"></i>${escapeHtml(t('action.details'))}
                                    </button>
                                </div>
                            </div>
                        `).join('')}
                    </div>`}
            </div>
        </div>
    `;

    container.querySelectorAll('.btn-open-suivi').forEach((btn) => {
        btn.addEventListener('click', () => renderSuiviStageDetail(api, container, Number(btn.dataset.id)));
    });
}

async function renderSuiviStageDetail(api, container, stageId) {
    container.innerHTML = `<div class="text-center py-5 text-body-secondary">${escapeHtml(t('common.loading'))}</div>`;

    const [stage, etapes, reunions, observations, livrables, evaluation] = await Promise.all([
        api.get(`/stages/${stageId}`),
        api.get(`/stages/${stageId}/etapes`),
        api.get(`/stages/${stageId}/reunions`),
        api.get(`/stages/${stageId}/observations`),
        api.get(`/stages/${stageId}/livrables`),
        api.get(`/stages/${stageId}/evaluation`)
    ]);

    container.innerHTML = `
        <div class="role-banner animate-in mb-4">
            <div class="d-flex flex-wrap justify-content-between align-items-start gap-3 position-relative">
                <div>
                    <div class="d-flex flex-wrap align-items-center gap-2 mb-2">
                        ${renderStatusBadge(stage.statut)}
                        <span class="role-banner-pill">${formatDate(stage.dateDebut)} → ${formatDate(stage.dateFin)}</span>
                    </div>
                    <h2 class="h4 fw-bold mb-1">${escapeHtml(stage.titre)}</h2>
                    <p class="banner-subtitle small mb-2">
                        <i class="bi bi-person me-1"></i><strong>${escapeHtml(stage.etudiantNomComplet || '-')}</strong>
                        <span class="mx-2">&bull;</span>
                        <i class="bi bi-building me-1"></i>${escapeHtml(stage.entrepriseNom || '-')}
                    </p>
                    <div class="progress portal-progress-lg bg-white bg-opacity-25" style="max-width: 380px;">
                        <div class="progress-bar bg-success fw-bold" style="width:${stage.pourcentageAvancement}%">${stage.pourcentageAvancement}%</div>
                    </div>
                </div>
                <div class="d-flex flex-wrap gap-2">
                    <button type="button" id="btn-teacher-stage-pdf" class="btn btn-light btn-sm fw-semibold">
                        <i class="bi bi-file-earmark-pdf-fill text-danger me-1"></i>PDF
                    </button>
                    <button id="btn-back-stagiaires" class="btn btn-light btn-sm fw-semibold">
                        <i class="bi bi-arrow-left me-1"></i>${escapeHtml(t('action.back'))}
                    </button>
                </div>
            </div>
        </div>

        <!-- Dernière note d'avancement de l'étudiant -->
        <div class="card border-0 shadow-sm border-start border-4 border-primary mb-4 animate-in delay-1">
            <div class="card-body py-3">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-1">
                    <span class="fw-semibold small text-primary">
                        <i class="bi bi-journal-text me-1"></i>${escapeHtml(t('teacher.studentNoteTitle'))}
                    </span>
                    ${stage.dateDernierAvancement
                        ? `<span class="badge rounded-pill text-bg-light border text-body-secondary small"><i class="bi bi-clock me-1"></i>${formatDateTime(stage.dateDernierAvancement)}</span>`
                        : ''}
                </div>
                ${stage.derniereDeclarationAvancement
                    ? `<p class="mb-0 text-body">${escapeHtml(stage.derniereDeclarationAvancement)}</p>`
                    : `<p class="mb-0 small text-body-secondary fst-italic">${escapeHtml(t('teacher.studentNoteEmpty'))}</p>`}
            </div>
        </div>

        <div class="row g-4">
            <!-- Étapes & Livrables unifiés -->
            <div class="col-12">
                <div class="card border-0 shadow-sm">
                    <div class="card-header bg-transparent fw-semibold">
                        <i class="bi bi-list-check text-primary me-2"></i>${escapeHtml(t('nav.etapesLivrables'))}
                    </div>
                    <div class="card-body pt-3">
                        ${(() => {
                            const stepOrderMap = { 1: 'CAHIER_DES_CHARGES', 2: 'RAPPORT_INTERMEDIAIRE', 3: 'CODE_SOURCE', 4: 'RAPPORT_FINAL', 5: 'PRESENTATION' };
                            const livList = Array.isArray(livrables) ? livrables : [];
                            const otherLivs = livList.filter((lv) => !lv.type || lv.type === 'AUTRE');
                            const rowClass = (st) => st === 'VALIDEE' ? 'is-validated' : (st === 'SOUMISE' ? 'is-submitted' : (st === 'A_REVOIR' ? 'is-rework' : ''));
                            const htmlSteps = (etapes || []).map((et) => {
                                const expectedType = stepOrderMap[et.ordre] || 'AUTRE';
                                const stepLivs = livList.filter((lv) => lv.type === expectedType);
                                return `
                                    <div class="milestone-row mb-3 ${rowClass(et.statut)}">
                                        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-2">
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
                                            <div>
                                                ${et.statut === 'SOUMISE'
                                                    ? `<button class="btn btn-sm btn-outline-success btn-validate-step" data-id="${et.id}">
                                                           <i class="bi bi-check2-circle me-1"></i>${escapeHtml(t('action.validate'))}
                                                       </button>`
                                                    : (et.statut === 'VALIDEE'
                                                        ? `<span class="badge rounded-pill bg-emerald-soft px-3 py-1"><i class="bi bi-check-circle-fill me-1"></i>${escapeHtml(t('etape.VALIDEE'))}</span>`
                                                        : `<span class="badge rounded-pill text-bg-light border text-body-secondary px-3 py-1"><i class="bi bi-clock me-1"></i>${escapeHtml(t('teacher.stepAwaitingSubmission'))}</span>`)}
                                            </div>
                                        </div>

                                        <div class="pt-2 border-top">
                                            ${stepLivs.length === 0
                                                ? `<div class="small text-body-secondary fst-italic"><i class="bi bi-inbox me-1"></i>${escapeHtml(t('student.noStepDeliverable'))}</div>`
                                                : `<div class="d-flex flex-column gap-1">
                                                    ${stepLivs.map((l) => `
                                                        <div class="d-flex flex-wrap align-items-center gap-2 py-1 px-2 rounded bg-light-subtle border small">
                                                            <span class="badge rounded-pill text-bg-primary">${escapeHtml(l.version || 'v1')}</span>
                                                            <strong>${escapeHtml(l.titre)}</strong>
                                                            ${l.nomFichier
                                                                ? `<button type="button" class="btn btn-link btn-sm p-0 text-success fw-semibold btn-dl-livrable" data-id="${l.id}" data-name="${escapeHtml(l.nomFichier)}">
                                                                       <i class="bi bi-paperclip me-1"></i>${escapeHtml(l.nomFichier)}
                                                                   </button>`
                                                                : `<a href="${safeUrl(l.urlLien)}" target="_blank" rel="noopener noreferrer" class="text-break">${escapeHtml(l.urlLien)}</a>`}
                                                        </div>
                                                    `).join('')}
                                                </div>`}
                                        </div>

                                        ${et.commentaireValidation
                                            ? `<div class="small text-body-secondary mt-2"><i class="bi bi-chat-dots me-1"></i>${escapeHtml(et.commentaireValidation)}</div>`
                                            : ''}
                                    </div>
                                `;
                            }).join('');
                            const htmlOthers = otherLivs.length > 0 ? `
                                <div class="mt-3 pt-2 border-top">
                                    <div class="small fw-semibold text-body-secondary mb-2">
                                        <i class="bi bi-paperclip me-1"></i>${escapeHtml(t('livrableType.AUTRE'))}
                                    </div>
                                    ${otherLivs.map((l) => `
                                        <div class="d-flex flex-wrap align-items-center gap-2 py-1 px-2 rounded bg-light-subtle border small mb-1">
                                            <span class="badge rounded-pill text-bg-secondary">${escapeHtml(l.version || 'v1')}</span>
                                            <strong>${escapeHtml(l.titre)}</strong>
                                            ${l.nomFichier
                                                ? `<button type="button" class="btn btn-link btn-sm p-0 text-success fw-semibold btn-dl-livrable" data-id="${l.id}" data-name="${escapeHtml(l.nomFichier)}">
                                                       <i class="bi bi-paperclip me-1"></i>${escapeHtml(l.nomFichier)}
                                                   </button>`
                                                : `<a href="${safeUrl(l.urlLien)}" target="_blank" rel="noopener noreferrer" class="text-break">${escapeHtml(l.urlLien)}</a>`}
                                        </div>
                                    `).join('')}
                                </div>
                            ` : '';
                            return htmlSteps + htmlOthers;
                        })()}
                    </div>
                </div>
            </div>

            <!-- Réunions -->
            <div class="col-lg-6">
                <div class="card border-0 shadow-sm h-100">
                    <div class="card-header bg-transparent d-flex justify-content-between align-items-center">
                        <span class="fw-semibold">${escapeHtml(t('nav.reunions'))}</span>
                        <button id="btn-add-reunion" class="btn btn-sm btn-primary">${escapeHtml(t('action.add'))}</button>
                    </div>
                    <div class="card-body">
                        ${!reunions || reunions.length === 0
                            ? `<p class="text-body-secondary small mb-0">${escapeHtml(t('common.noData'))}</p>`
                            : reunions.map((r) => `
                                <div class="border rounded p-2 mb-2">
                                    <div class="d-flex justify-content-between align-items-center">
                                        <strong>${escapeHtml(r.sujet)}</strong>
                                        ${renderMeetingBadge(r.statut)}
                                    </div>
                                    <div class="small text-body-secondary">${formatDateTime(r.dateReunion)} • ${escapeHtml(r.lieuOuLien || '-')}</div>
                                    ${r.compteRendu ? `<p class="small mt-1 mb-1">${escapeHtml(r.compteRendu)}</p>` : ''}
                                    <div class="mt-2 d-flex gap-2">
                                        <button class="btn btn-sm btn-outline-primary btn-edit-reunion" data-id="${r.id}">${escapeHtml(t('action.edit'))}</button>
                                        <button class="btn btn-sm btn-outline-danger btn-del-reunion" data-id="${r.id}">${escapeHtml(t('action.delete'))}</button>
                                    </div>
                                </div>
                            `).join('')}
                    </div>
                </div>
            </div>

            <!-- Observations -->
            <div class="col-lg-6">
                <div class="card border-0 shadow-sm h-100">
                    <div class="card-header bg-transparent d-flex justify-content-between align-items-center">
                        <span class="fw-semibold">${escapeHtml(t('nav.observations'))}</span>
                        <button id="btn-add-obs" class="btn btn-sm btn-primary">${escapeHtml(t('action.add'))}</button>
                    </div>
                    <div class="card-body">
                        ${!observations || observations.length === 0
                            ? `<p class="text-body-secondary small mb-0">${escapeHtml(t('common.noData'))}</p>`
                            : observations.map((o) => renderObservationCard(
                                o,
                                `<button class="btn btn-sm btn-outline-danger btn-del-obs" data-id="${o.id}"><i class="bi bi-trash"></i></button>`
                            )).join('')}
                    </div>
                </div>
            </div>

            <!-- Évaluation finale -->
            <div class="col-12">
                <div class="card border-0 shadow-sm h-100">
                    <div class="card-header bg-transparent fw-semibold">${escapeHtml(t('nav.evaluation'))}</div>
                    <div class="card-body">
                        ${stage.pourcentageAvancement < 100 ? `
                            <div class="alert alert-warning d-flex align-items-center gap-2 mb-0">
                                <i class="bi bi-lock-fill fs-5"></i>
                                <span class="small fw-semibold">${escapeHtml(t('teacher.evalLocked'))}</span>
                            </div>
                        ` : `
                        ${evaluation ? `
                            <div class="milestone-row is-validated mb-2">
                                <div class="d-flex justify-content-between align-items-start gap-2">
                                    <div>
                                        <div class="fs-4 fw-bold text-success mb-1">${evaluation.noteEncadrant} / 20</div>
                                        <div class="small mb-1">${escapeHtml(evaluation.appreciationFinale || '')}</div>
                                        <small class="text-body-secondary">${escapeHtml(t('field.dateSoutenance'))} : ${formatDate(evaluation.dateSoutenance)}</small>
                                    </div>
                                    <button type="button" id="btn-toggle-eval-edit" class="btn btn-sm btn-outline-primary">
                                        <i class="bi bi-pencil me-1"></i>${escapeHtml(t('action.edit'))}
                                    </button>
                                </div>
                            </div>
                        ` : ''}
                        <form id="evaluation-form" class="row g-2 ${evaluation ? 'd-none mt-2' : ''}">
                            <div class="col-md-6">
                                <label class="form-label small">${escapeHtml(t('field.note'))}</label>
                                <input type="number" step="0.25" min="0" max="20" name="noteEncadrant" class="form-control form-control-sm"
                                       value="${evaluation?.noteEncadrant ?? ''}" required>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small">${escapeHtml(t('field.dateSoutenance'))}</label>
                                <input type="date" name="dateSoutenance" id="csr-eval-date" class="form-control form-control-sm"
                                       value="${formatDate(evaluation?.dateSoutenance) === '-' ? '' : formatDate(evaluation?.dateSoutenance)}">
                            </div>
                            <div class="col-12">
                                <label class="form-label small">${escapeHtml(t('field.appreciation'))}</label>
                                <textarea name="appreciationFinale" class="form-control form-control-sm" rows="2">${escapeHtml(evaluation?.appreciationFinale || '')}</textarea>
                            </div>
                            <div class="col-12">
                                <div class="form-check">
                                    <input class="form-check-input" type="checkbox" id="eval-validee" ${evaluation?.validee ? 'checked' : ''}>
                                    <label class="form-check-label small" for="eval-validee">${escapeHtml(t('field.validee'))}</label>
                                </div>
                            </div>
                            <div class="col-12 d-flex gap-2">
                                <button type="submit" class="btn btn-sm btn-success">${escapeHtml(t('action.save'))}</button>
                                ${evaluation ? `<button type="button" id="btn-cancel-eval-edit" class="btn btn-sm btn-outline-secondary">${escapeHtml(t('action.cancel'))}</button>` : ''}
                            </div>
                        </form>
                        `}
                    </div>
                </div>
            </div>
        </div>
    `;

    const evalDateInput = document.getElementById('csr-eval-date');
    if (evalDateInput) {
        const minEval = new Date(Date.now() + 7 * 24 * 60 * 60 * 1000);
        const pad = (n) => String(n).padStart(2, '0');
        evalDateInput.setAttribute('min', `${minEval.getFullYear()}-${pad(minEval.getMonth() + 1)}-${pad(minEval.getDate())}`);
    }
    const evalFormEl = document.getElementById('evaluation-form');
    const toggleEvalBtn = document.getElementById('btn-toggle-eval-edit');
    const cancelEvalBtn = document.getElementById('btn-cancel-eval-edit');
    if (toggleEvalBtn && evalFormEl) {
        toggleEvalBtn.addEventListener('click', () => evalFormEl.classList.toggle('d-none'));
    }
    if (cancelEvalBtn && evalFormEl) {
        cancelEvalBtn.addEventListener('click', () => evalFormEl.classList.add('d-none'));
    }

    const teacherPdfBtn = document.getElementById('btn-teacher-stage-pdf');
    if (teacherPdfBtn) {
        teacherPdfBtn.addEventListener('click', () => openPdfInNewTab(api, stageId));
    }

    document.getElementById('btn-back-stagiaires').addEventListener('click', () => renderMesStagiaires(api, container));

    container.querySelectorAll('.btn-validate-step').forEach((btn) => {
        btn.addEventListener('click', () => {
            const body = openModal(t('modal.validateStep'), `
                <form id="validate-step-form" class="row g-3">
                    <div class="col-12">
                        <label class="form-label">${escapeHtml(t('field.statut'))}</label>
                        <select name="statut" class="form-select">
                            <option value="VALIDEE">${escapeHtml(t('etape.VALIDEE'))}</option>
                            <option value="A_REVOIR">${escapeHtml(t('etape.A_REVOIR'))}</option>
                        </select>
                    </div>
                    <div class="col-12">
                        <label class="form-label">${escapeHtml(t('field.commentaire'))}</label>
                        <textarea name="commentaire" class="form-control" rows="3"></textarea>
                    </div>
                    <div class="col-12 d-flex justify-content-end gap-2">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">${escapeHtml(t('action.cancel'))}</button>
                        <button type="submit" class="btn btn-success">${escapeHtml(t('action.save'))}</button>
                    </div>
                </form>
            `);
            body.querySelector('#validate-step-form').addEventListener('submit', async (ev) => {
                ev.preventDefault();
                const fd = new FormData(ev.target);
                try {
                    await api.patch(`/etapes/${btn.dataset.id}/valider`, {
                        statut: fd.get('statut'),
                        commentaire: fd.get('commentaire').trim()
                    });
                    closeModal();
                    showToast(t('action.updated'), 'success');
                    renderSuiviStageDetail(api, container, stageId);
                } catch (err) {
                    showToast(formatApiError(err), 'danger');
                }
            });
        });
    });

    document.getElementById('btn-add-reunion').addEventListener('click', () => {
        openReunionModal(api, stageId, null, () => renderSuiviStageDetail(api, container, stageId));
    });

    container.querySelectorAll('.btn-edit-reunion').forEach((btn) => {
        btn.addEventListener('click', () => {
            const item = reunions.find((r) => r.id === Number(btn.dataset.id));
            openReunionModal(api, stageId, item, () => renderSuiviStageDetail(api, container, stageId));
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

    container.querySelectorAll('.btn-del-reunion').forEach((btn) => {
        btn.addEventListener('click', () => {
            const item = reunions.find((r) => r.id === Number(btn.dataset.id));
            confirmDeleteModal(item?.sujet || '', async () => {
                try {
                    await api.del(`/reunions/${btn.dataset.id}`);
                    showToast(t('action.deleted'), 'success');
                    renderSuiviStageDetail(api, container, stageId);
                } catch (err) {
                    showToast(formatApiError(err), 'danger');
                }
            });
        });
    });

    document.getElementById('btn-add-obs').addEventListener('click', () => {
        const body = openModal(t('modal.newObservation'), `
            <form id="obs-form" class="row g-3">
                <div class="col-12">
                    <label class="form-label">${escapeHtml(t('field.contenu'))} *</label>
                    <textarea name="contenu" class="form-control" rows="3" required></textarea>
                </div>
                <div class="col-12">
                    <label class="form-label">${escapeHtml(t('field.recommandation'))}</label>
                    <textarea name="recommandation" class="form-control" rows="2"></textarea>
                </div>
                <div class="col-12">
                    <div class="form-check">
                        <input class="form-check-input" type="checkbox" id="obs-imp">
                        <label class="form-check-label" for="obs-imp">${escapeHtml(t('field.importante'))}</label>
                    </div>
                </div>
                <div class="col-12 d-flex justify-content-end gap-2">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">${escapeHtml(t('action.cancel'))}</button>
                    <button type="submit" class="btn btn-primary">${escapeHtml(t('action.save'))}</button>
                </div>
            </form>
        `);
        body.querySelector('#obs-form').addEventListener('submit', async (ev) => {
            ev.preventDefault();
            const fd = new FormData(ev.target);
            try {
                await api.post(`/stages/${stageId}/observations`, {
                    contenu: fd.get('contenu').trim(),
                    recommandation: fd.get('recommandation').trim(),
                    importante: body.querySelector('#obs-imp').checked
                });
                closeModal();
                showToast(t('action.saved'), 'success');
                renderSuiviStageDetail(api, container, stageId);
            } catch (err) {
                showToast(formatApiError(err), 'danger');
            }
        });
    });

    container.querySelectorAll('.btn-del-obs').forEach((btn) => {
        btn.addEventListener('click', () => {
            const item = observations.find((o) => o.id === Number(btn.dataset.id));
            confirmDeleteModal(item?.contenu || '', async () => {
                try {
                    await api.del(`/observations/${btn.dataset.id}`);
                    showToast(t('action.deleted'), 'success');
                    renderSuiviStageDetail(api, container, stageId);
                } catch (err) {
                    showToast(formatApiError(err), 'danger');
                }
            });
        });
    });

    const evalSubmitForm = document.getElementById('evaluation-form');
    if (evalSubmitForm) {
        evalSubmitForm.addEventListener('submit', async (ev) => {
            ev.preventDefault();
            const fd = new FormData(ev.target);
            try {
                await api.put(`/stages/${stageId}/evaluation`, {
                    noteEncadrant: Number(fd.get('noteEncadrant')),
                    dateSoutenance: fd.get('dateSoutenance') || null,
                    appreciationFinale: fd.get('appreciationFinale').trim(),
                    validee: document.getElementById('eval-validee').checked
                });
                showToast(t('action.saved'), 'success');
                renderSuiviStageDetail(api, container, stageId);
            } catch (err) {
                showToast(formatApiError(err), 'danger');
            }
        });
    }
}

function openReunionModal(api, stageId, reunion, onSaved) {
    const isEdit = Boolean(reunion);
    const statuts = ['PLANIFIEE', 'REALISEE', 'ANNULEE'];
    const defaultDate = reunion?.dateReunion ? String(reunion.dateReunion).slice(0, 16) : '';
    const now = new Date();
    const pad = (n) => String(n).padStart(2, '0');
    const minDateTime = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}T${pad(now.getHours())}:${pad(now.getMinutes())}`;
    const body = openModal(isEdit ? t('modal.editReunion') : t('modal.newReunion'), `
        <form id="reunion-form" class="row g-3">
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.date'))} *</label>
                <input type="datetime-local" name="dateReunion" class="form-control" value="${defaultDate}" ${isEdit ? '' : `min="${minDateTime}"`} required>
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.statut'))}</label>
                <select name="statut" class="form-select">
                    ${statuts.map((s) => {
                        const lockPlanifiee = isEdit && s === 'PLANIFIEE' && (reunion.statut === 'REALISEE' || reunion.statut === 'ANNULEE');
                        return `<option value="${s}" ${(reunion?.statut || 'PLANIFIEE') === s ? 'selected' : ''} ${lockPlanifiee ? 'disabled' : ''}>${escapeHtml(t(`reunion.${s}`))}</option>`;
                    }).join('')}
                </select>
            </div>
            <div class="col-12">
                <label class="form-label">${escapeHtml(t('field.sujet'))} *</label>
                <input name="sujet" class="form-control" value="${escapeHtml(reunion?.sujet || '')}" required>
            </div>
            <div class="col-12">
                <label class="form-label">${escapeHtml(t('field.lieuOuLien'))}</label>
                <input name="lieuOuLien" class="form-control" value="${escapeHtml(reunion?.lieuOuLien || '')}">
            </div>
            <div class="col-12">
                <label class="form-label">${escapeHtml(t('field.compteRendu'))}</label>
                <textarea name="compteRendu" class="form-control" rows="3">${escapeHtml(reunion?.compteRendu || '')}</textarea>
            </div>
            <div class="col-12 d-flex justify-content-end gap-2">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">${escapeHtml(t('action.cancel'))}</button>
                <button type="submit" class="btn btn-primary">${escapeHtml(t('action.save'))}</button>
            </div>
        </form>
    `);

    body.querySelector('#reunion-form').addEventListener('submit', async (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        const payload = {
            dateReunion: fd.get('dateReunion'),
            statut: fd.get('statut'),
            sujet: fd.get('sujet').trim(),
            lieuOuLien: fd.get('lieuOuLien').trim(),
            compteRendu: fd.get('compteRendu').trim()
        };
        try {
            if (isEdit) {
                await api.put(`/reunions/${reunion.id}`, payload);
            } else {
                await api.post(`/stages/${stageId}/reunions`, payload);
            }
            closeModal();
            showToast(t('action.saved'), 'success');
            onSaved();
        } catch (err) {
            showToast(formatApiError(err), 'danger');
        }
    });
}
