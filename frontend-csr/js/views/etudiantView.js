import { t } from '../i18n.js';
import {
    closeModal,
    escapeHtml,
    formatApiError,
    formatDate,
    formatDateTime,
    openModal,
    renderMeetingBadge,
    renderStatusBadge,
    renderStepBadge,
    safeUrl,
    showToast
} from '../ui.js';

/**
 * Espace Étudiant stagiaire :
 * - Consultation de son stage actif (/api/v1/stages/mon-stage)
 * - Déclaration d'avancement, soumission d'étapes, dépôt/suppression de livrables,
 *   lecture des réunions, observations et évaluation finale.
 */
export async function renderEtudiantView(api, container) {
    container.innerHTML = `<div class="text-center py-5 text-body-secondary">${escapeHtml(t('common.loading'))}</div>`;

    let stage;
    try {
        stage = await api.get('/stages/mon-stage');
    } catch (err) {
        if (err.status === 404) {
            container.innerHTML = `<div class="alert alert-info">${escapeHtml(t('student.noStage'))}</div>`;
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

    container.innerHTML = `
        <!-- Fiche synthétique du stage + Déclaration d'avancement -->
        <div class="row g-4 mb-4">
            <div class="col-lg-7">
                <div class="card border-0 shadow-sm h-100">
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-start gap-2 mb-2">
                            <h2 class="h5 mb-0">${escapeHtml(stage.titre)}</h2>
                            ${renderStatusBadge(stage.statut)}
                        </div>
                        <p class="text-body-secondary small mb-3">${escapeHtml(stage.description || '')}</p>
                        <div class="row g-2 small mb-3">
                            <div class="col-md-6"><strong>${escapeHtml(t('field.entreprise'))} :</strong> ${escapeHtml(stage.entrepriseNom || '-')}</div>
                            <div class="col-md-6"><strong>${escapeHtml(t('field.enseignant'))} :</strong> ${escapeHtml(stage.enseignantNomComplet || t('common.unassigned'))}</div>
                            <div class="col-md-6"><strong>${escapeHtml(t('field.technologies'))} :</strong> ${escapeHtml(stage.technologies || '-')}</div>
                            <div class="col-md-6"><strong>${escapeHtml(t('field.date'))} :</strong> ${formatDate(stage.dateDebut)} → ${formatDate(stage.dateFin)}</div>
                        </div>
                        <label class="form-label small fw-semibold">${escapeHtml(t('field.avancement'))} : ${stage.pourcentageAvancement}%</label>
                        <div class="progress mb-2">
                            <div class="progress-bar bg-success" style="width:${stage.pourcentageAvancement}%">${stage.pourcentageAvancement}%</div>
                        </div>
                        ${stage.derniereDeclarationAvancement
                            ? `<small class="text-body-secondary"><strong>${escapeHtml(t('student.lastDeclaration'))} :</strong> ${escapeHtml(stage.derniereDeclarationAvancement)}</small>`
                            : ''}
                    </div>
                </div>
            </div>

            <div class="col-lg-5">
                <div class="card border-0 shadow-sm h-100">
                    <div class="card-header bg-transparent fw-semibold">${escapeHtml(t('student.declareProgress'))}</div>
                    <div class="card-body">
                        <form id="avancement-form" class="row g-3">
                            <div class="col-12">
                                <label class="form-label small">${escapeHtml(t('field.avancement'))} (<span id="av-val">${stage.pourcentageAvancement}</span>%)</label>
                                <input type="range" min="0" max="100" step="5" name="pourcentage" id="av-range"
                                       class="form-range" value="${stage.pourcentageAvancement}">
                            </div>
                            <div class="col-12">
                                <label class="form-label small">${escapeHtml(t('field.commentaire'))}</label>
                                <textarea name="commentaire" class="form-control form-control-sm" rows="2">${escapeHtml(stage.derniereDeclarationAvancement || '')}</textarea>
                            </div>
                            <div class="col-12">
                                <button type="submit" class="btn btn-sm btn-primary w-100">${escapeHtml(t('action.save'))}</button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>

        <!-- Étapes de progression -->
        <div class="card border-0 shadow-sm mb-4">
            <div class="card-header bg-transparent fw-semibold">${escapeHtml(t('nav.etapes'))}</div>
            <div class="table-responsive">
                <table class="table align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th>#</th>
                            <th>${escapeHtml(t('field.titre'))}</th>
                            <th>${escapeHtml(t('field.echeance'))}</th>
                            <th>${escapeHtml(t('field.statut'))}</th>
                            <th>${escapeHtml(t('field.commentaire'))}</th>
                            <th class="text-end">${escapeHtml(t('common.actions'))}</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${(etapes || []).map((et) => `
                            <tr>
                                <td>${et.ordre}</td>
                                <td class="fw-semibold">${escapeHtml(et.titre)}</td>
                                <td>${formatDate(et.dateEcheance)}</td>
                                <td>${renderStepBadge(et.statut)}</td>
                                <td class="small">${escapeHtml(et.commentaireValidation || '-')}</td>
                                <td class="text-end">
                                    ${et.statut !== 'VALIDEE'
                                        ? `<button class="btn btn-sm btn-outline-primary btn-submit-step" data-id="${et.id}">${escapeHtml(t('action.submitStep'))}</button>`
                                        : '<i class="bi bi-check-circle-fill text-success"></i>'}
                                </td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            </div>
        </div>

        <div class="row g-4">
            <!-- Livrables -->
            <div class="col-lg-6">
                <div class="card border-0 shadow-sm h-100">
                    <div class="card-header bg-transparent d-flex justify-content-between align-items-center">
                        <span class="fw-semibold">${escapeHtml(t('nav.livrables'))}</span>
                        <button id="btn-add-livrable" class="btn btn-sm btn-primary">${escapeHtml(t('action.add'))}</button>
                    </div>
                    <div class="card-body">
                        ${!livrables || livrables.length === 0
                            ? `<p class="text-body-secondary small mb-0">${escapeHtml(t('common.noData'))}</p>`
                            : livrables.map((l) => `
                                <div class="border rounded p-2 mb-2 d-flex justify-content-between align-items-center gap-2">
                                    <div>
                                        <div class="fw-semibold small">${escapeHtml(l.titre)} <span class="badge text-bg-light border text-body">${escapeHtml(t(`livrableType.${l.type}`))}</span></div>
                                        <a href="${safeUrl(l.urlLien)}" target="_blank" rel="noopener noreferrer" class="small">${escapeHtml(l.urlLien)}</a>
                                    </div>
                                    <button class="btn btn-sm btn-outline-danger btn-del-livrable" data-id="${l.id}"><i class="bi bi-trash"></i></button>
                                </div>
                            `).join('')}
                    </div>
                </div>
            </div>

            <!-- Observations & Réunions & Évaluation -->
            <div class="col-lg-6">
                <div class="card border-0 shadow-sm mb-4">
                    <div class="card-header bg-transparent fw-semibold">${escapeHtml(t('nav.observations'))}</div>
                    <div class="card-body">
                        ${!observations || observations.length === 0
                            ? `<p class="text-body-secondary small mb-0">${escapeHtml(t('common.noData'))}</p>`
                            : observations.map((o) => `
                                <div class="border rounded p-2 mb-2 ${o.importante ? 'border-warning' : ''}">
                                    <small class="text-body-secondary">${escapeHtml(o.auteurNomComplet || '')} • ${formatDateTime(o.dateCreation)}</small>
                                    <div class="small fw-semibold">${escapeHtml(o.contenu)}</div>
                                    ${o.recommandation ? `<div class="small text-primary">${escapeHtml(o.recommandation)}</div>` : ''}
                                </div>
                            `).join('')}
                    </div>
                </div>

                <div class="card border-0 shadow-sm mb-4">
                    <div class="card-header bg-transparent fw-semibold">${escapeHtml(t('nav.reunions'))}</div>
                    <div class="card-body">
                        ${!reunions || reunions.length === 0
                            ? `<p class="text-body-secondary small mb-0">${escapeHtml(t('common.noData'))}</p>`
                            : reunions.map((r) => `
                                <div class="border rounded p-2 mb-2">
                                    <div class="d-flex justify-content-between">
                                        <strong class="small">${escapeHtml(r.sujet)}</strong>
                                        ${renderMeetingBadge(r.statut)}
                                    </div>
                                    <small class="text-body-secondary">${formatDateTime(r.dateReunion)} • ${escapeHtml(r.lieuOuLien || '-')}</small>
                                </div>
                            `).join('')}
                    </div>
                </div>

                <div class="card border-0 shadow-sm">
                    <div class="card-header bg-transparent fw-semibold">${escapeHtml(t('nav.evaluation'))}</div>
                    <div class="card-body">
                        ${!evaluation
                            ? `<p class="text-body-secondary small mb-0">${escapeHtml(t('student.noEvaluation'))}</p>`
                            : `<div class="fs-5 fw-bold text-success mb-1">${evaluation.noteEncadrant} / 20</div>
                               <div class="small mb-1">${escapeHtml(evaluation.appreciationFinale || '')}</div>
                               <small class="text-body-secondary">${escapeHtml(t('field.dateSoutenance'))} : ${formatDate(evaluation.dateSoutenance)}</small>`}
                    </div>
                </div>
            </div>
        </div>
    `;

    const range = document.getElementById('av-range');
    const avVal = document.getElementById('av-val');
    range.addEventListener('input', () => { avVal.textContent = range.value; });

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

    container.querySelectorAll('.btn-submit-step').forEach((btn) => {
        btn.addEventListener('click', async () => {
            try {
                await api.patch(`/etapes/${btn.dataset.id}/soumettre`, {});
                showToast(t('action.updated'), 'success');
                renderEtudiantView(api, container);
            } catch (err) {
                showToast(formatApiError(err), 'danger');
            }
        });
    });

    document.getElementById('btn-add-livrable').addEventListener('click', () => {
        const types = ['CAHIER_CHARGES', 'RAPPORT_INTERMEDIAIRE', 'RAPPORT_FINAL', 'CODE_SOURCE', 'PRESENTATION', 'AUTRE'];
        const body = openModal(t('modal.newLivrable'), `
            <form id="livrable-form" class="row g-3">
                <div class="col-md-8">
                    <label class="form-label">${escapeHtml(t('field.titre'))} *</label>
                    <input name="titre" class="form-control" required>
                </div>
                <div class="col-md-4">
                    <label class="form-label">${escapeHtml(t('field.version'))}</label>
                    <input name="version" class="form-control" value="1.0">
                </div>
                <div class="col-md-6">
                    <label class="form-label">${escapeHtml(t('field.type'))} *</label>
                    <select name="type" class="form-select">
                        ${types.map((tp) => `<option value="${tp}">${escapeHtml(t(`livrableType.${tp}`))}</option>`).join('')}
                    </select>
                </div>
                <div class="col-md-6">
                    <label class="form-label">${escapeHtml(t('field.urlLien'))} *</label>
                    <input type="url" name="urlLien" class="form-control" placeholder="https://..." required>
                </div>
                <div class="col-12">
                    <label class="form-label">${escapeHtml(t('field.description'))}</label>
                    <textarea name="description" class="form-control" rows="2"></textarea>
                </div>
                <div class="col-12 d-flex justify-content-end gap-2">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">${escapeHtml(t('action.cancel'))}</button>
                    <button type="submit" class="btn btn-primary">${escapeHtml(t('action.save'))}</button>
                </div>
            </form>
        `);
        body.querySelector('#livrable-form').addEventListener('submit', async (ev) => {
            ev.preventDefault();
            const fd = new FormData(ev.target);
            try {
                await api.post(`/stages/${stage.id}/livrables`, {
                    titre: fd.get('titre').trim(),
                    version: fd.get('version').trim(),
                    type: fd.get('type'),
                    urlLien: fd.get('urlLien').trim(),
                    description: fd.get('description').trim()
                });
                closeModal();
                showToast(t('action.saved'), 'success');
                renderEtudiantView(api, container);
            } catch (err) {
                showToast(formatApiError(err), 'danger');
            }
        });
    });

    container.querySelectorAll('.btn-del-livrable').forEach((btn) => {
        btn.addEventListener('click', async () => {
            if (!window.confirm(t('action.confirmDelete'))) return;
            try {
                await api.del(`/livrables/${btn.dataset.id}`);
                showToast(t('action.deleted'), 'success');
                renderEtudiantView(api, container);
            } catch (err) {
                showToast(formatApiError(err), 'danger');
            }
        });
    });
}
