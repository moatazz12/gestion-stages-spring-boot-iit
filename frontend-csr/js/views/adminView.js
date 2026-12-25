import { t } from '../i18n.js';
import {
    closeModal,
    confirmDeleteModal,
    escapeHtml,
    formatApiError,
    formatDate,
    openModal,
    openPdfInNewTab,
    renderPagination,
    renderStatusBadge,
    showToast
} from '../ui.js';

let activeCharts = [];

function destroyCharts() {
    activeCharts.forEach((chart) => chart.destroy());
    activeCharts = [];
}

/**
 * Espace Administrateur pédagogique :
 * - Tableau de bord KPI & graphiques Chart.js (/api/v1/statistiques)
 * - CRUD paginés Étudiants, Enseignants, Entreprises, Stages + Affectation + Aperçu XML
 */
export async function renderAdminTab(api, container, tab) {
    destroyCharts();
    container.innerHTML = `<div class="text-center py-5 text-body-secondary">${escapeHtml(t('common.loading'))}</div>`;

    try {
        if (tab === 'dashboard') {
            await renderDashboard(api, container);
        } else if (tab === 'etudiants') {
            await renderEtudiants(api, container);
        } else if (tab === 'enseignants') {
            await renderEnseignants(api, container);
        } else if (tab === 'entreprises') {
            await renderEntreprises(api, container);
        } else if (tab === 'stages') {
            await renderStages(api, container);
        }
    } catch (err) {
        showToast(formatApiError(err), 'danger');
        container.innerHTML = `<div class="alert alert-danger">${escapeHtml(formatApiError(err))}</div>`;
    }
}

// =============================================================================
// 1. Tableau de bord KPI & Graphiques Chart.js
// =============================================================================
async function renderDashboard(api, container) {
    const stats = await api.get('/statistiques');

    const kpis = [
        { label: t('kpi.totalEtudiants'), value: stats.totalEtudiants, icon: 'bi-people-fill', color: 'primary' },
        { label: t('kpi.totalEnseignants'), value: stats.totalEnseignants, icon: 'bi-person-badge-fill', color: 'success' },
        { label: t('kpi.totalEntreprises'), value: stats.totalEntreprises, icon: 'bi-building-fill', color: 'info' },
        { label: t('kpi.totalStages'), value: stats.totalStages, icon: 'bi-briefcase-fill', color: 'warning' },
        { label: t('kpi.sansEncadrant'), value: stats.stagesSansEncadrant, icon: 'bi-exclamation-triangle-fill', color: 'danger' },
        { label: t('kpi.progressionMoyenne'), value: `${Math.round(stats.progressionMoyenne || 0)} %`, icon: 'bi-graph-up-arrow', color: 'secondary' }
    ];

    container.innerHTML = `
        <div class="role-banner animate-in mb-4">
            <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 position-relative">
                <div>
                    <h2 class="h4 fw-bold mb-1">${escapeHtml(t('nav.dashboard'))}</h2>
                    <p class="banner-subtitle small mb-0">${escapeHtml(t('admin.dashboardSubtitle'))}</p>
                </div>
                <div class="d-flex flex-wrap align-items-center gap-2">
                    <button id="btn-dashboard-export-excel" class="btn btn-light btn-sm fw-semibold">
                        <i class="bi bi-file-earmark-excel-fill text-success me-1"></i>${escapeHtml(t('admin.exportExcel'))}
                    </button>
                    <span class="role-banner-pill">
                        <i class="bi bi-briefcase-fill me-1"></i>${escapeHtml(stats.totalStages)} ${escapeHtml(t('nav.stages'))}
                    </span>
                </div>
            </div>
        </div>

        <div class="row g-3 mb-4">
            ${kpis.map((k, idx) => `
                <div class="col-6 col-md-4 col-lg-2 animate-in delay-${Math.min(4, Math.floor(idx / 2) + 1)}">
                    <div class="card kpi-card border-0 shadow-sm h-100">
                        <div class="card-body d-flex flex-column justify-content-between">
                            <div class="d-flex justify-content-between align-items-center mb-2">
                                <span class="kpi-icon text-bg-${k.color} bg-opacity-75"><i class="bi ${k.icon}"></i></span>
                            </div>
                            <div class="fs-4 fw-bold">${escapeHtml(k.value)}</div>
                            <div class="small text-body-secondary">${escapeHtml(k.label)}</div>
                        </div>
                    </div>
                </div>
            `).join('')}
        </div>

        <div class="row g-3 animate-in delay-3">
            <div class="col-lg-4">
                <div class="card border-0 shadow-sm h-100">
                    <div class="card-header bg-transparent fw-semibold">${escapeHtml(t('kpi.chartStatuts'))}</div>
                    <div class="card-body"><div class="chart-box"><canvas id="chart-statuts"></canvas></div></div>
                </div>
            </div>
            <div class="col-lg-4">
                <div class="card border-0 shadow-sm h-100">
                    <div class="card-header bg-transparent fw-semibold">${escapeHtml(t('kpi.chartEntreprises'))}</div>
                    <div class="card-body"><div class="chart-box"><canvas id="chart-entreprises"></canvas></div></div>
                </div>
            </div>
            <div class="col-lg-4">
                <div class="card border-0 shadow-sm h-100">
                    <div class="card-header bg-transparent fw-semibold">${escapeHtml(t('kpi.chartFilieres'))}</div>
                    <div class="card-body"><div class="chart-box"><canvas id="chart-filieres"></canvas></div></div>
                </div>
            </div>
        </div>
    `;

    const dashExcelBtn = document.getElementById('btn-dashboard-export-excel');
    if (dashExcelBtn) {
        dashExcelBtn.addEventListener('click', async () => {
            try {
                await api.downloadBlob('/exports/stages.xlsx', 'stages-iit.xlsx');
            } catch (err) {
                showToast(formatApiError(err), 'danger');
            }
        });
    }

    if (typeof window.Chart !== 'undefined') {
        const statutEntries = Object.entries(stats.stagesParStatut || {});
        activeCharts.push(new window.Chart(document.getElementById('chart-statuts'), {
            type: 'doughnut',
            data: {
                labels: statutEntries.map(([k]) => t(`statut.${k}`)),
                datasets: [{ data: statutEntries.map(([, v]) => v), backgroundColor: ['#4f46e5', '#10b981', '#06b6d4', '#f59e0b', '#f43f5e'], borderWidth: 0 }]
            },
            options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { position: 'bottom' } } }
        }));

        const entEntries = Object.entries(stats.stagesParEntreprise || {});
        activeCharts.push(new window.Chart(document.getElementById('chart-entreprises'), {
            type: 'bar',
            data: {
                labels: entEntries.map(([k]) => k),
                datasets: [{ label: t('nav.stages'), data: entEntries.map(([, v]) => v), backgroundColor: '#4f46e5', borderRadius: 6 }]
            },
            options: { responsive: true, maintainAspectRatio: false, scales: { y: { beginAtZero: true, ticks: { stepSize: 1 } } } }
        }));

        const filEntries = Object.entries(stats.stagesParFiliere || {});
        activeCharts.push(new window.Chart(document.getElementById('chart-filieres'), {
            type: 'bar',
            data: {
                labels: filEntries.map(([k]) => k),
                datasets: [{ label: t('nav.stages'), data: filEntries.map(([, v]) => v), backgroundColor: '#10b981', borderRadius: 6 }]
            },
            options: { responsive: true, maintainAspectRatio: false, scales: { y: { beginAtZero: true, ticks: { stepSize: 1 } } } }
        }));
    }
}

// =============================================================================
// 2. Gestion Étudiants (CRUD + Pagination + Filtres)
// =============================================================================
async function renderEtudiants(api, container, state = { page: 0, motCle: '', filiere: '' }) {
    const params = new URLSearchParams({ page: state.page, size: 8 });
    if (state.motCle) params.set('motCle', state.motCle);
    if (state.filiere) params.set('filiere', state.filiere);

    const [pageData, filieres] = await Promise.all([
        api.get(`/etudiants?${params}`),
        api.get('/etudiants/filieres')
    ]);

    container.innerHTML = `
        <div class="card border-0 shadow-sm">
            <div class="card-body">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                    <h2 class="h5 mb-0"><i class="bi bi-people-fill text-primary me-2"></i>${escapeHtml(t('nav.etudiants'))}</h2>
                    <button id="btn-add-etudiant" class="btn btn-primary btn-sm">
                        <i class="bi bi-plus-lg me-1"></i>${escapeHtml(t('action.add'))}
                    </button>
                </div>

                <form id="filter-etudiants-form" class="row g-2 mb-3 filter-toolbar mx-0">
                    <div class="col-md-5">
                        <input name="motCle" class="form-control form-control-sm" value="${escapeHtml(state.motCle)}"
                               placeholder="${escapeHtml(t('action.search'))}...">
                    </div>
                    <div class="col-md-4">
                        <select name="filiere" class="form-select form-select-sm">
                            <option value="">${escapeHtml(t('field.filiere'))} : ${escapeHtml(t('common.all'))}</option>
                            ${(filieres || []).map((f) => `<option value="${escapeHtml(f)}" ${f === state.filiere ? 'selected' : ''}>${escapeHtml(f)}</option>`).join('')}
                        </select>
                    </div>
                    <div class="col-md-3 d-flex gap-2">
                        <button type="submit" class="btn btn-sm btn-outline-primary flex-grow-1">${escapeHtml(t('action.search'))}</button>
                        <button type="button" id="btn-reset-etudiants" class="btn btn-sm btn-outline-secondary">${escapeHtml(t('action.reset'))}</button>
                    </div>
                </form>

                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>${escapeHtml(t('field.numeroCarte'))}</th>
                                <th>${escapeHtml(t('field.nom'))} & ${escapeHtml(t('field.prenom'))}</th>
                                <th>${escapeHtml(t('field.email'))}</th>
                                <th>${escapeHtml(t('field.filiere'))}</th>
                                <th>${escapeHtml(t('field.niveau'))}</th>
                                <th class="text-end">${escapeHtml(t('common.actions'))}</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${pageData.content.length === 0
                                ? `<tr><td colspan="6" class="text-center text-body-secondary py-4">${escapeHtml(t('common.noData'))}</td></tr>`
                                : pageData.content.map((e) => `
                                    <tr>
                                        <td><span class="badge text-bg-light border text-body">${escapeHtml(e.numeroCarte)}</span></td>
                                        <td class="fw-semibold">${escapeHtml(e.prenom)} ${escapeHtml(e.nom)}</td>
                                        <td>${escapeHtml(e.email)}</td>
                                        <td>${escapeHtml(e.filiere)}</td>
                                        <td>${escapeHtml(e.niveau || '-')}</td>
                                        <td class="text-end text-nowrap">
                                            <button class="btn btn-sm btn-outline-primary btn-edit-etu" data-id="${e.id}" title="${escapeHtml(t('action.edit'))}"><i class="bi bi-pencil"></i></button>
                                            <button class="btn btn-sm btn-outline-danger btn-del-etu" data-id="${e.id}" title="${escapeHtml(t('action.delete'))}"><i class="bi bi-trash"></i></button>
                                        </td>
                                    </tr>
                                `).join('')}
                        </tbody>
                    </table>
                </div>
                <div id="etudiants-pagination"></div>
            </div>
        </div>
    `;

    document.getElementById('etudiants-pagination').appendChild(
        renderPagination(pageData, (nextPage) => renderEtudiants(api, container, { ...state, page: nextPage }))
    );

    document.getElementById('filter-etudiants-form').addEventListener('submit', (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        renderEtudiants(api, container, { page: 0, motCle: fd.get('motCle').trim(), filiere: fd.get('filiere') });
    });

    document.getElementById('btn-reset-etudiants').addEventListener('click', () => {
        renderEtudiants(api, container, { page: 0, motCle: '', filiere: '' });
    });

    document.getElementById('btn-add-etudiant').addEventListener('click', () => {
        openEtudiantFormModal(api, null, () => renderEtudiants(api, container, state));
    });

    container.querySelectorAll('.btn-edit-etu').forEach((btn) => {
        btn.addEventListener('click', () => {
            const item = pageData.content.find((x) => x.id === Number(btn.dataset.id));
            openEtudiantFormModal(api, item, () => renderEtudiants(api, container, state));
        });
    });

    container.querySelectorAll('.btn-del-etu').forEach((btn) => {
        btn.addEventListener('click', () => {
            const item = pageData.content.find((x) => x.id === Number(btn.dataset.id));
            const label = item ? `${item.prenom} ${item.nom}` : '';
            confirmDeleteModal(label, async () => {
                try {
                    await api.del(`/etudiants/${btn.dataset.id}`);
                    showToast(t('action.deleted'), 'success');
                    renderEtudiants(api, container, state);
                } catch (err) {
                    showToast(formatApiError(err), 'danger');
                }
            });
        });
    });
}

function openEtudiantFormModal(api, etudiant, onSaved) {
    const isEdit = Boolean(etudiant);
    const body = openModal(isEdit ? t('modal.editEtudiant') : t('modal.newEtudiant'), `
        <form id="etudiant-modal-form" class="row g-3">
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.nom'))} *</label>
                <input name="nom" class="form-control" value="${escapeHtml(etudiant?.nom || '')}" required>
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.prenom'))} *</label>
                <input name="prenom" class="form-control" value="${escapeHtml(etudiant?.prenom || '')}" required>
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.email'))} *</label>
                <input type="email" name="email" class="form-control" value="${escapeHtml(etudiant?.email || '')}" required>
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.motDePasse'))} ${isEdit ? '' : '*'}</label>
                <input type="password" name="motDePasse" class="form-control" placeholder="${isEdit ? escapeHtml(t('field.motDePasseHint')) : ''}" ${isEdit ? '' : 'required'}>
            </div>
            <div class="col-md-4">
                <label class="form-label">${escapeHtml(t('field.numeroCarte'))} *</label>
                <input name="numeroCarte" class="form-control" value="${escapeHtml(etudiant?.numeroCarte || '')}" required>
            </div>
            <div class="col-md-4">
                <label class="form-label">${escapeHtml(t('field.filiere'))} *</label>
                <input name="filiere" class="form-control" value="${escapeHtml(etudiant?.filiere || '')}" required>
            </div>
            <div class="col-md-4">
                <label class="form-label">${escapeHtml(t('field.telephone'))}</label>
                <input name="telephone" class="form-control" value="${escapeHtml(etudiant?.telephone || '')}">
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.niveau'))}</label>
                <input name="niveau" class="form-control" value="${escapeHtml(etudiant?.niveau || '')}">
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.promotion'))}</label>
                <input name="promotion" class="form-control" value="${escapeHtml(etudiant?.promotion || '2026-2027')}">
            </div>
            <div class="col-12 d-flex justify-content-end gap-2 mt-3">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">${escapeHtml(t('action.cancel'))}</button>
                <button type="submit" class="btn btn-primary">${escapeHtml(t('action.save'))}</button>
            </div>
        </form>
    `);

    body.querySelector('#etudiant-modal-form').addEventListener('submit', async (ev) => {
        ev.preventDefault();
        const payload = Object.fromEntries(new FormData(ev.target).entries());
        if (!payload.motDePasse) delete payload.motDePasse;
        try {
            if (isEdit) {
                await api.put(`/etudiants/${etudiant.id}`, payload);
            } else {
                await api.post('/etudiants', payload);
            }
            closeModal();
            showToast(t('action.saved'), 'success');
            onSaved();
        } catch (err) {
            showToast(formatApiError(err), 'danger');
        }
    });
}

// =============================================================================
// 3. Gestion Enseignants (CRUD + Pagination + Filtres)
// =============================================================================
async function renderEnseignants(api, container, state = { page: 0, motCle: '', specialite: '' }) {
    const params = new URLSearchParams({ page: state.page, size: 8 });
    if (state.motCle) params.set('motCle', state.motCle);
    if (state.specialite) params.set('specialite', state.specialite);

    const [pageData, specialites] = await Promise.all([
        api.get(`/enseignants?${params}`),
        api.get('/enseignants/specialites')
    ]);

    container.innerHTML = `
        <div class="card border-0 shadow-sm">
            <div class="card-body">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                    <h2 class="h5 mb-0"><i class="bi bi-person-badge-fill text-success me-2"></i>${escapeHtml(t('nav.enseignants'))}</h2>
                    <button id="btn-add-enseignant" class="btn btn-primary btn-sm">
                        <i class="bi bi-plus-lg me-1"></i>${escapeHtml(t('action.add'))}
                    </button>
                </div>

                <form id="filter-ens-form" class="row g-2 mb-3 filter-toolbar mx-0">
                    <div class="col-md-5">
                        <input name="motCle" class="form-control form-control-sm" value="${escapeHtml(state.motCle)}"
                               placeholder="${escapeHtml(t('action.search'))}...">
                    </div>
                    <div class="col-md-4">
                        <select name="specialite" class="form-select form-select-sm">
                            <option value="">${escapeHtml(t('field.specialite'))} : ${escapeHtml(t('common.all'))}</option>
                            ${(specialites || []).map((s) => `<option value="${escapeHtml(s)}" ${s === state.specialite ? 'selected' : ''}>${escapeHtml(s)}</option>`).join('')}
                        </select>
                    </div>
                    <div class="col-md-3 d-flex gap-2">
                        <button type="submit" class="btn btn-sm btn-outline-primary flex-grow-1">${escapeHtml(t('action.search'))}</button>
                        <button type="button" id="btn-reset-ens" class="btn btn-sm btn-outline-secondary">${escapeHtml(t('action.reset'))}</button>
                    </div>
                </form>

                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>${escapeHtml(t('field.matricule'))}</th>
                                <th>${escapeHtml(t('field.nom'))} & ${escapeHtml(t('field.prenom'))}</th>
                                <th>${escapeHtml(t('field.email'))}</th>
                                <th>${escapeHtml(t('field.specialite'))}</th>
                                <th>${escapeHtml(t('field.charge'))}</th>
                                <th class="text-end">${escapeHtml(t('common.actions'))}</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${pageData.content.length === 0
                                ? `<tr><td colspan="6" class="text-center text-body-secondary py-4">${escapeHtml(t('common.noData'))}</td></tr>`
                                : pageData.content.map((e) => `
                                    <tr>
                                        <td><span class="badge text-bg-light border text-body">${escapeHtml(e.matricule)}</span></td>
                                        <td class="fw-semibold">${escapeHtml(e.prenom)} ${escapeHtml(e.nom)}</td>
                                        <td>${escapeHtml(e.email)}</td>
                                        <td>${escapeHtml(e.specialite || '-')}</td>
                                        <td><span class="badge text-bg-info">${e.nombreStagesEncadres} / ${e.capaciteMaxEtudiants}</span></td>
                                        <td class="text-end text-nowrap">
                                            <button class="btn btn-sm btn-outline-primary btn-edit-ens" data-id="${e.id}"><i class="bi bi-pencil"></i></button>
                                            <button class="btn btn-sm btn-outline-danger btn-del-ens" data-id="${e.id}"><i class="bi bi-trash"></i></button>
                                        </td>
                                    </tr>
                                `).join('')}
                        </tbody>
                    </table>
                </div>
                <div id="ens-pagination"></div>
            </div>
        </div>
    `;

    document.getElementById('ens-pagination').appendChild(
        renderPagination(pageData, (nextPage) => renderEnseignants(api, container, { ...state, page: nextPage }))
    );

    document.getElementById('filter-ens-form').addEventListener('submit', (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        renderEnseignants(api, container, { page: 0, motCle: fd.get('motCle').trim(), specialite: fd.get('specialite') });
    });

    document.getElementById('btn-reset-ens').addEventListener('click', () => {
        renderEnseignants(api, container, { page: 0, motCle: '', specialite: '' });
    });

    document.getElementById('btn-add-enseignant').addEventListener('click', () => {
        openEnseignantFormModal(api, null, () => renderEnseignants(api, container, state));
    });

    container.querySelectorAll('.btn-edit-ens').forEach((btn) => {
        btn.addEventListener('click', () => {
            const item = pageData.content.find((x) => x.id === Number(btn.dataset.id));
            openEnseignantFormModal(api, item, () => renderEnseignants(api, container, state));
        });
    });

    container.querySelectorAll('.btn-del-ens').forEach((btn) => {
        btn.addEventListener('click', () => {
            const item = pageData.content.find((x) => x.id === Number(btn.dataset.id));
            const label = item ? `${item.prenom} ${item.nom}` : '';
            confirmDeleteModal(label, async () => {
                try {
                    await api.del(`/enseignants/${btn.dataset.id}`);
                    showToast(t('action.deleted'), 'success');
                    renderEnseignants(api, container, state);
                } catch (err) {
                    showToast(formatApiError(err), 'danger');
                }
            });
        });
    });
}

function openEnseignantFormModal(api, ens, onSaved) {
    const isEdit = Boolean(ens);
    const body = openModal(isEdit ? t('modal.editEnseignant') : t('modal.newEnseignant'), `
        <form id="ens-modal-form" class="row g-3">
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.nom'))} *</label>
                <input name="nom" class="form-control" value="${escapeHtml(ens?.nom || '')}" required>
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.prenom'))} *</label>
                <input name="prenom" class="form-control" value="${escapeHtml(ens?.prenom || '')}" required>
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.email'))} *</label>
                <input type="email" name="email" class="form-control" value="${escapeHtml(ens?.email || '')}" required>
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.motDePasse'))} ${isEdit ? '' : '*'}</label>
                <input type="password" name="motDePasse" class="form-control" placeholder="${isEdit ? escapeHtml(t('field.motDePasseHint')) : ''}" ${isEdit ? '' : 'required'}>
            </div>
            <div class="col-md-4">
                <label class="form-label">${escapeHtml(t('field.matricule'))} *</label>
                <input name="matricule" class="form-control" value="${escapeHtml(ens?.matricule || '')}" required>
            </div>
            <div class="col-md-4">
                <label class="form-label">${escapeHtml(t('field.specialite'))}</label>
                <input name="specialite" class="form-control" value="${escapeHtml(ens?.specialite || '')}">
            </div>
            <div class="col-md-4">
                <label class="form-label">${escapeHtml(t('field.grade'))}</label>
                <input name="grade" class="form-control" value="${escapeHtml(ens?.grade || '')}">
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.telephone'))}</label>
                <input name="telephone" class="form-control" value="${escapeHtml(ens?.telephone || '')}">
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.capacite'))}</label>
                <input type="number" min="1" max="50" name="capaciteMaxEtudiants" class="form-control" value="${ens?.capaciteMaxEtudiants || 10}">
            </div>
            <div class="col-12 d-flex justify-content-end gap-2 mt-3">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">${escapeHtml(t('action.cancel'))}</button>
                <button type="submit" class="btn btn-primary">${escapeHtml(t('action.save'))}</button>
            </div>
        </form>
    `);

    body.querySelector('#ens-modal-form').addEventListener('submit', async (ev) => {
        ev.preventDefault();
        const payload = Object.fromEntries(new FormData(ev.target).entries());
        payload.capaciteMaxEtudiants = Number(payload.capaciteMaxEtudiants || 10);
        if (!payload.motDePasse) delete payload.motDePasse;
        try {
            if (isEdit) {
                await api.put(`/enseignants/${ens.id}`, payload);
            } else {
                await api.post('/enseignants', payload);
            }
            closeModal();
            showToast(t('action.saved'), 'success');
            onSaved();
        } catch (err) {
            showToast(formatApiError(err), 'danger');
        }
    });
}

// =============================================================================
// 4. Gestion Entreprises (CRUD + Pagination + Filtres)
// =============================================================================
async function renderEntreprises(api, container, state = { page: 0, motCle: '', ville: '' }) {
    const params = new URLSearchParams({ page: state.page, size: 8 });
    if (state.motCle) params.set('motCle', state.motCle);
    if (state.ville) params.set('ville', state.ville);

    const [pageData, villes] = await Promise.all([
        api.get(`/entreprises?${params}`),
        api.get('/entreprises/villes')
    ]);

    container.innerHTML = `
        <div class="card border-0 shadow-sm">
            <div class="card-body">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                    <h2 class="h5 mb-0"><i class="bi bi-building-fill text-info me-2"></i>${escapeHtml(t('nav.entreprises'))}</h2>
                    <button id="btn-add-entreprise" class="btn btn-primary btn-sm">
                        <i class="bi bi-plus-lg me-1"></i>${escapeHtml(t('action.add'))}
                    </button>
                </div>

                <form id="filter-ent-form" class="row g-2 mb-3 filter-toolbar mx-0">
                    <div class="col-md-5">
                        <input name="motCle" class="form-control form-control-sm" value="${escapeHtml(state.motCle)}"
                               placeholder="${escapeHtml(t('action.search'))}...">
                    </div>
                    <div class="col-md-4">
                        <select name="ville" class="form-select form-select-sm">
                            <option value="">${escapeHtml(t('field.ville'))} : ${escapeHtml(t('common.all'))}</option>
                            ${(villes || []).map((v) => `<option value="${escapeHtml(v)}" ${v === state.ville ? 'selected' : ''}>${escapeHtml(v)}</option>`).join('')}
                        </select>
                    </div>
                    <div class="col-md-3 d-flex gap-2">
                        <button type="submit" class="btn btn-sm btn-outline-primary flex-grow-1">${escapeHtml(t('action.search'))}</button>
                        <button type="button" id="btn-reset-ent" class="btn btn-sm btn-outline-secondary">${escapeHtml(t('action.reset'))}</button>
                    </div>
                </form>

                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>${escapeHtml(t('field.nom'))}</th>
                                <th>${escapeHtml(t('field.secteur'))}</th>
                                <th>${escapeHtml(t('field.ville'))}</th>
                                <th>${escapeHtml(t('field.tuteur'))}</th>
                                <th>${escapeHtml(t('field.email'))}</th>
                                <th class="text-end">${escapeHtml(t('common.actions'))}</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${pageData.content.length === 0
                                ? `<tr><td colspan="6" class="text-center text-body-secondary py-4">${escapeHtml(t('common.noData'))}</td></tr>`
                                : pageData.content.map((e) => `
                                    <tr>
                                        <td class="fw-semibold">${escapeHtml(e.nom)}</td>
                                        <td>${escapeHtml(e.secteur || '-')}</td>
                                        <td>${escapeHtml(e.ville || '-')}</td>
                                        <td>${escapeHtml(e.tuteurEntreprise || '-')}</td>
                                        <td>${escapeHtml(e.emailContact || '-')}</td>
                                        <td class="text-end text-nowrap">
                                            <button class="btn btn-sm btn-outline-primary btn-edit-ent" data-id="${e.id}"><i class="bi bi-pencil"></i></button>
                                            <button class="btn btn-sm btn-outline-danger btn-del-ent" data-id="${e.id}"><i class="bi bi-trash"></i></button>
                                        </td>
                                    </tr>
                                `).join('')}
                        </tbody>
                    </table>
                </div>
                <div id="ent-pagination"></div>
            </div>
        </div>
    `;

    document.getElementById('ent-pagination').appendChild(
        renderPagination(pageData, (nextPage) => renderEntreprises(api, container, { ...state, page: nextPage }))
    );

    document.getElementById('filter-ent-form').addEventListener('submit', (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        renderEntreprises(api, container, { page: 0, motCle: fd.get('motCle').trim(), ville: fd.get('ville') });
    });

    document.getElementById('btn-reset-ent').addEventListener('click', () => {
        renderEntreprises(api, container, { page: 0, motCle: '', ville: '' });
    });

    document.getElementById('btn-add-entreprise').addEventListener('click', () => {
        openEntrepriseFormModal(api, null, () => renderEntreprises(api, container, state));
    });

    container.querySelectorAll('.btn-edit-ent').forEach((btn) => {
        btn.addEventListener('click', () => {
            const item = pageData.content.find((x) => x.id === Number(btn.dataset.id));
            openEntrepriseFormModal(api, item, () => renderEntreprises(api, container, state));
        });
    });

    container.querySelectorAll('.btn-del-ent').forEach((btn) => {
        btn.addEventListener('click', () => {
            const item = pageData.content.find((x) => x.id === Number(btn.dataset.id));
            confirmDeleteModal(item?.nom || '', async () => {
                try {
                    await api.del(`/entreprises/${btn.dataset.id}`);
                    showToast(t('action.deleted'), 'success');
                    renderEntreprises(api, container, state);
                } catch (err) {
                    showToast(formatApiError(err), 'danger');
                }
            });
        });
    });
}

function openEntrepriseFormModal(api, ent, onSaved) {
    const isEdit = Boolean(ent);
    const body = openModal(isEdit ? t('modal.editEntreprise') : t('modal.newEntreprise'), `
        <form id="ent-modal-form" class="row g-3">
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.nom'))} *</label>
                <input name="nom" class="form-control" value="${escapeHtml(ent?.nom || '')}" required>
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.secteur'))}</label>
                <input name="secteur" class="form-control" value="${escapeHtml(ent?.secteur || '')}">
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.ville'))}</label>
                <input name="ville" class="form-control" value="${escapeHtml(ent?.ville || '')}">
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.adresse'))}</label>
                <input name="adresse" class="form-control" value="${escapeHtml(ent?.adresse || '')}">
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.email'))}</label>
                <input type="email" name="emailContact" class="form-control" value="${escapeHtml(ent?.emailContact || '')}">
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.telephone'))}</label>
                <input name="telephone" class="form-control" value="${escapeHtml(ent?.telephone || '')}">
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.tuteur'))}</label>
                <input name="tuteurEntreprise" class="form-control" value="${escapeHtml(ent?.tuteurEntreprise || '')}">
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.siteWeb'))}</label>
                <input name="siteWeb" class="form-control" value="${escapeHtml(ent?.siteWeb || '')}">
            </div>
            <div class="col-12">
                <div class="form-check">
                    <input class="form-check-input" type="checkbox" name="partenaire" id="ent-partenaire" ${ent?.partenaire !== false ? 'checked' : ''}>
                    <label class="form-check-label" for="ent-partenaire">${escapeHtml(t('field.partenaire'))}</label>
                </div>
            </div>
            <div class="col-12 d-flex justify-content-end gap-2 mt-3">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">${escapeHtml(t('action.cancel'))}</button>
                <button type="submit" class="btn btn-primary">${escapeHtml(t('action.save'))}</button>
            </div>
        </form>
    `);

    body.querySelector('#ent-modal-form').addEventListener('submit', async (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        const payload = Object.fromEntries(fd.entries());
        payload.partenaire = body.querySelector('#ent-partenaire').checked;
        try {
            if (isEdit) {
                await api.put(`/entreprises/${ent.id}`, payload);
            } else {
                await api.post('/entreprises', payload);
            }
            closeModal();
            showToast(t('action.saved'), 'success');
            onSaved();
        } catch (err) {
            showToast(formatApiError(err), 'danger');
        }
    });
}

// =============================================================================
// 5. Gestion Stages, Affectation Encadrant & Aperçu XML (Atelier 5)
// =============================================================================
async function renderStages(api, container, state = { page: 0, motCle: '', statut: '' }) {
    const params = new URLSearchParams({ page: state.page, size: 8 });
    if (state.motCle) params.set('motCle', state.motCle);
    if (state.statut) params.set('statut', state.statut);

    const [pageData, etudiantsPage, enseignantsPage, entreprisesPage] = await Promise.all([
        api.get(`/stages?${params}`),
        api.get('/etudiants?page=0&size=100'),
        api.get('/enseignants?page=0&size=100'),
        api.get('/entreprises?page=0&size=100')
    ]);

    const statuts = ['EN_ATTENTE', 'EN_COURS', 'VALIDE', 'TERMINE', 'ANNULE'];

    container.innerHTML = `
        <div class="card border-0 shadow-sm">
            <div class="card-body">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                    <h2 class="h5 mb-0"><i class="bi bi-briefcase-fill text-warning me-2"></i>${escapeHtml(t('nav.stages'))}</h2>
                    <div class="d-flex gap-2">
                        <button id="btn-export-stages-excel" class="btn btn-outline-success btn-sm">
                            <i class="bi bi-file-earmark-excel-fill me-1"></i>${escapeHtml(t('admin.exportExcel'))}
                        </button>
                        <button id="btn-add-stage" class="btn btn-primary btn-sm">
                            <i class="bi bi-plus-lg me-1"></i>${escapeHtml(t('action.add'))}
                        </button>
                    </div>
                </div>

                <form id="filter-stages-form" class="row g-2 mb-3 filter-toolbar mx-0">
                    <div class="col-md-5">
                        <input name="motCle" class="form-control form-control-sm" value="${escapeHtml(state.motCle)}"
                               placeholder="${escapeHtml(t('action.search'))}...">
                    </div>
                    <div class="col-md-4">
                        <select name="statut" class="form-select form-select-sm">
                            <option value="">${escapeHtml(t('field.statut'))} : ${escapeHtml(t('common.all'))}</option>
                            ${statuts.map((s) => `<option value="${s}" ${s === state.statut ? 'selected' : ''}>${escapeHtml(t(`statut.${s}`))}</option>`).join('')}
                        </select>
                    </div>
                    <div class="col-md-3 d-flex gap-2">
                        <button type="submit" class="btn btn-sm btn-outline-primary flex-grow-1">${escapeHtml(t('action.search'))}</button>
                        <button type="button" id="btn-reset-stages" class="btn btn-sm btn-outline-secondary">${escapeHtml(t('action.reset'))}</button>
                    </div>
                </form>

                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>${escapeHtml(t('field.titre'))}</th>
                                <th>${escapeHtml(t('field.etudiant'))}</th>
                                <th>${escapeHtml(t('field.entreprise'))}</th>
                                <th>${escapeHtml(t('field.enseignant'))}</th>
                                <th>${escapeHtml(t('field.statut'))}</th>
                                <th>${escapeHtml(t('field.avancement'))}</th>
                                <th class="text-end">${escapeHtml(t('common.actions'))}</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${pageData.content.length === 0
                                ? `<tr><td colspan="7" class="text-center text-body-secondary py-4">${escapeHtml(t('common.noData'))}</td></tr>`
                                : pageData.content.map((s) => `
                                    <tr>
                                        <td>
                                            <div class="fw-semibold">${escapeHtml(s.titre)}</div>
                                            <small class="text-body-secondary">${formatDate(s.dateDebut)} → ${formatDate(s.dateFin)}</small>
                                        </td>
                                        <td>${escapeHtml(s.etudiantNomComplet || '-')}</td>
                                        <td>${escapeHtml(s.entrepriseNom || '-')}</td>
                                        <td>${s.enseignantNomComplet ? escapeHtml(s.enseignantNomComplet) : `<span class="badge text-bg-warning">${escapeHtml(t('common.unassigned'))}</span>`}</td>
                                        <td>${renderStatusBadge(s.statut)}</td>
                                        <td style="min-width:110px;">
                                            <div class="progress">
                                                <div class="progress-bar bg-success" style="width:${s.pourcentageAvancement}%">${s.pourcentageAvancement}%</div>
                                            </div>
                                        </td>
                                        <td class="text-end text-nowrap">
                                            <button class="btn btn-sm btn-outline-danger btn-pdf-stage" data-id="${s.id}" title="PDF">
                                                <i class="bi bi-file-earmark-pdf-fill me-1"></i>PDF
                                            </button>
                                            ${(s.statut !== 'TERMINE' && s.statut !== 'ANNULE')
                                                ? `<button class="btn btn-sm btn-outline-info btn-assign-stage" data-id="${s.id}" title="${escapeHtml(t('action.assign'))}"><i class="bi bi-person-plus"></i></button>`
                                                : `<span class="badge text-bg-light border text-success me-1"><i class="bi bi-lock-fill"></i></span>`}
                                            <button class="btn btn-sm btn-outline-primary btn-edit-stage" data-id="${s.id}" title="${escapeHtml(t('action.edit'))}"><i class="bi bi-pencil"></i></button>
                                            <button class="btn btn-sm btn-outline-danger btn-del-stage" data-id="${s.id}" title="${escapeHtml(t('action.delete'))}"><i class="bi bi-trash"></i></button>
                                        </td>
                                    </tr>
                                `).join('')}
                        </tbody>
                    </table>
                </div>
                <div id="stages-pagination"></div>
            </div>
        </div>
    `;

    document.getElementById('stages-pagination').appendChild(
        renderPagination(pageData, (nextPage) => renderStages(api, container, { ...state, page: nextPage }))
    );

    document.getElementById('filter-stages-form').addEventListener('submit', (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        renderStages(api, container, { page: 0, motCle: fd.get('motCle').trim(), statut: fd.get('statut') });
    });

    document.getElementById('btn-reset-stages').addEventListener('click', () => {
        renderStages(api, container, { page: 0, motCle: '', statut: '' });
    });

    document.getElementById('btn-export-stages-excel').addEventListener('click', async () => {
        try {
            await api.downloadBlob('/exports/stages.xlsx', 'stages-iit.xlsx');
        } catch (err) {
            showToast(formatApiError(err), 'danger');
        }
    });

    document.getElementById('btn-add-stage').addEventListener('click', () => {
        openStageFormModal(api, null, etudiantsPage.content, enseignantsPage.content, entreprisesPage.content, () => renderStages(api, container, state));
    });

    container.querySelectorAll('.btn-pdf-stage').forEach((btn) => {
        btn.addEventListener('click', () => openPdfInNewTab(api, Number(btn.dataset.id)));
    });

    container.querySelectorAll('.btn-edit-stage').forEach((btn) => {
        btn.addEventListener('click', () => {
            const item = pageData.content.find((x) => x.id === Number(btn.dataset.id));
            openStageFormModal(api, item, etudiantsPage.content, enseignantsPage.content, entreprisesPage.content, () => renderStages(api, container, state));
        });
    });

    container.querySelectorAll('.btn-assign-stage').forEach((btn) => {
        btn.addEventListener('click', () => {
            const item = pageData.content.find((x) => x.id === Number(btn.dataset.id));
            openAssignModal(api, item, enseignantsPage.content, () => renderStages(api, container, state));
        });
    });

    container.querySelectorAll('.btn-del-stage').forEach((btn) => {
        btn.addEventListener('click', () => {
            const item = pageData.content.find((x) => x.id === Number(btn.dataset.id));
            confirmDeleteModal(item?.titre || '', async () => {
                try {
                    await api.del(`/stages/${btn.dataset.id}`);
                    showToast(t('action.deleted'), 'success');
                    renderStages(api, container, state);
                } catch (err) {
                    showToast(formatApiError(err), 'danger');
                }
            });
        });
    });
}

function openStageFormModal(api, stage, etudiants, enseignants, entreprises, onSaved) {
    const isEdit = Boolean(stage);
    const statuts = ['EN_ATTENTE', 'EN_COURS', 'VALIDE', 'TERMINE', 'ANNULE'];
    const body = openModal(isEdit ? t('modal.editStage') : t('modal.newStage'), `
        <form id="stage-modal-form" class="row g-3">
            <div class="col-12">
                <label class="form-label">${escapeHtml(t('field.titre'))} *</label>
                <input name="titre" class="form-control" value="${escapeHtml(stage?.titre || '')}" required>
            </div>
            <div class="col-12">
                <label class="form-label">${escapeHtml(t('field.description'))}</label>
                <textarea name="description" class="form-control" rows="2">${escapeHtml(stage?.description || '')}</textarea>
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.technologies'))}</label>
                <input name="technologies" class="form-control" value="${escapeHtml(stage?.technologies || '')}">
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.statut'))}</label>
                <select name="statut" class="form-select">
                    ${statuts.map((s) => `<option value="${s}" ${(stage?.statut || 'EN_ATTENTE') === s ? 'selected' : ''}>${escapeHtml(t(`statut.${s}`))}</option>`).join('')}
                </select>
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.dateDebut'))} *</label>
                <input type="date" name="dateDebut" class="form-control" value="${formatDate(stage?.dateDebut) === '-' ? '' : formatDate(stage?.dateDebut)}" required>
            </div>
            <div class="col-md-6">
                <label class="form-label">${escapeHtml(t('field.dateFin'))} *</label>
                <input type="date" name="dateFin" class="form-control" value="${formatDate(stage?.dateFin) === '-' ? '' : formatDate(stage?.dateFin)}" required>
            </div>
            <div class="col-md-4">
                <label class="form-label">${escapeHtml(t('field.etudiant'))} *</label>
                <select name="etudiantId" class="form-select" required>
                    ${etudiants.map((e) => `<option value="${e.id}" ${stage?.etudiantId === e.id ? 'selected' : ''}>${escapeHtml(e.prenom)} ${escapeHtml(e.nom)}</option>`).join('')}
                </select>
            </div>
            <div class="col-md-4">
                <label class="form-label">${escapeHtml(t('field.entreprise'))} *</label>
                <select name="entrepriseId" class="form-select" required>
                    ${entreprises.map((e) => `<option value="${e.id}" ${stage?.entrepriseId === e.id ? 'selected' : ''}>${escapeHtml(e.nom)}</option>`).join('')}
                </select>
            </div>
            <div class="col-md-4">
                <label class="form-label">${escapeHtml(t('field.enseignant'))}</label>
                <select name="enseignantId" class="form-select">
                    <option value="">— ${escapeHtml(t('common.unassigned'))} —</option>
                    ${enseignants.map((e) => `<option value="${e.id}" ${stage?.enseignantId === e.id ? 'selected' : ''}>${escapeHtml(e.prenom)} ${escapeHtml(e.nom)}</option>`).join('')}
                </select>
            </div>
            <div class="col-12 d-flex justify-content-end gap-2 mt-3">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">${escapeHtml(t('action.cancel'))}</button>
                <button type="submit" class="btn btn-primary">${escapeHtml(t('action.save'))}</button>
            </div>
        </form>
    `);

    body.querySelector('#stage-modal-form').addEventListener('submit', async (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        const payload = {
            titre: fd.get('titre').trim(),
            description: fd.get('description').trim(),
            technologies: fd.get('technologies').trim(),
            dateDebut: fd.get('dateDebut'),
            dateFin: fd.get('dateFin'),
            statut: fd.get('statut'),
            etudiantId: Number(fd.get('etudiantId')),
            entrepriseId: Number(fd.get('entrepriseId')),
            enseignantId: fd.get('enseignantId') ? Number(fd.get('enseignantId')) : null
        };
        try {
            if (isEdit) {
                await api.put(`/stages/${stage.id}`, payload);
            } else {
                await api.post('/stages', payload);
            }
            closeModal();
            showToast(t('action.saved'), 'success');
            onSaved();
        } catch (err) {
            showToast(formatApiError(err), 'danger');
        }
    });
}

function openAssignModal(api, stage, enseignants, onSaved) {
    const body = openModal(t('modal.assignTeacher'), `
        <form id="assign-modal-form" class="row g-3">
            <div class="col-12">
                <p class="mb-2"><strong>${escapeHtml(stage.titre)}</strong> — ${escapeHtml(stage.etudiantNomComplet || '')}</p>
                <label class="form-label">${escapeHtml(t('field.enseignant'))} *</label>
                <select name="enseignantId" class="form-select" required>
                    ${enseignants.map((e) => {
                        const full = e.nombreStagesEncadres >= e.capaciteMaxEtudiants && e.id !== stage.enseignantId;
                        return `<option value="${e.id}" ${stage.enseignantId === e.id ? 'selected' : ''} ${full ? 'disabled' : ''}>${escapeHtml(e.prenom)} ${escapeHtml(e.nom)} (${e.nombreStagesEncadres} / ${e.capaciteMaxEtudiants})</option>`;
                    }).join('')}
                </select>
            </div>
            <div class="col-12 d-flex justify-content-end gap-2 mt-3">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">${escapeHtml(t('action.cancel'))}</button>
                <button type="submit" class="btn btn-primary">${escapeHtml(t('action.assign'))}</button>
            </div>
        </form>
    `);

    body.querySelector('#assign-modal-form').addEventListener('submit', async (ev) => {
        ev.preventDefault();
        const enseignantId = Number(new FormData(ev.target).get('enseignantId'));
        try {
            await api.patch(`/stages/${stage.id}/affectation`, { enseignantId });
            closeModal();
            showToast(t('action.updated'), 'success');
            onSaved();
        } catch (err) {
            showToast(formatApiError(err), 'danger');
        }
    });
}
