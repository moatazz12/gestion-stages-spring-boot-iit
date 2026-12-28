import { t } from './i18n.js';

/**
 * Fonctions utilitaires UI partagées entre les vues Admin, Enseignant et Étudiant.
 */

export function escapeHtml(value) {
    if (value === null || value === undefined) {
        return '';
    }
    return String(value)
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}

export function safeUrl(url) {
    const trimmed = String(url || '').trim();
    if (/^https?:\/\//i.test(trimmed)) {
        return escapeHtml(trimmed);
    }
    return '#';
}

export function showToast(message, variant = 'primary') {
    const toastEl = document.getElementById('app-toast');
    const toastBody = document.getElementById('app-toast-body');
    if (!toastEl || !toastBody) {
        return;
    }
    toastEl.className = `toast align-items-center text-bg-${variant} border-0`;
    toastBody.textContent = message;
    bootstrap.Toast.getOrCreateInstance(toastEl, { autohide: true, delay: 3500 }).show();
}

export function formatApiError(err) {
    if (err && err.payload && err.payload.fieldErrors) {
        const details = Object.values(err.payload.fieldErrors).join(' | ');
        if (details) {
            return `${err.message} : ${details}`;
        }
    }
    return (err && err.message) ? err.message : 'Erreur API';
}

export function openModal(title, bodyHtml) {
    const modalEl = document.getElementById('app-modal');
    document.getElementById('app-modal-title').textContent = title;
    document.getElementById('app-modal-body').innerHTML = bodyHtml;
    bootstrap.Modal.getOrCreateInstance(modalEl).show();
    return document.getElementById('app-modal-body');
}

export function closeModal() {
    const modalEl = document.getElementById('app-modal');
    const instance = bootstrap.Modal.getInstance(modalEl);
    if (instance) {
        instance.hide();
    }
}

export function confirmDeleteModal(itemLabel, onConfirm) {
    const body = openModal(t('modal.deleteTitle'), `
        <div class="text-center py-2">
            <div class="csr-delete-icon mx-auto mb-3">
                <i class="bi bi-exclamation-triangle-fill"></i>
            </div>
            <p class="text-body-secondary mb-1">${escapeHtml(t('modal.deleteMessage'))}</p>
            ${itemLabel ? `<p class="fw-semibold mb-4">${escapeHtml(itemLabel)}</p>` : '<div class="mb-3"></div>'}
            <div class="d-flex justify-content-center gap-2">
                <button type="button" class="btn btn-outline-secondary px-4" data-bs-dismiss="modal">${escapeHtml(t('action.cancel'))}</button>
                <button type="button" id="csr-confirm-delete-btn" class="btn btn-danger px-4">
                    <i class="bi bi-trash me-1"></i>${escapeHtml(t('modal.deleteConfirm'))}
                </button>
            </div>
        </div>
    `);
    const confirmBtn = body.querySelector('#csr-confirm-delete-btn');
    if (confirmBtn) {
        confirmBtn.addEventListener('click', async () => {
            confirmBtn.disabled = true;
            closeModal();
            await onConfirm();
        });
    }
}

export async function openPdfInNewTab(api, stageId) {
    const fallbackName = `fiche-stage-${stageId}.pdf`;
    const pdfTab = window.open('', '_blank');
    if (pdfTab) {
        pdfTab.document.open();
        pdfTab.document.write(`<!DOCTYPE html>
<html lang="fr">
<head><meta charset="UTF-8"><title>${escapeHtml(fallbackName)}</title></head>
<body style="margin:0;height:100vh;display:flex;align-items:center;justify-content:center;font-family:system-ui,sans-serif;background:#f4f7fb;color:#0b3b82;">
    <div>${escapeHtml(t('common.loading'))}</div>
</body>
</html>`);
        pdfTab.document.close();
    }

    try {
        const { blobUrl, filename } = await api.fetchBlobWithFilename(`/exports/stages/${stageId}/pdf`, fallbackName);
        if (!pdfTab || pdfTab.closed) {
            window.URL.revokeObjectURL(blobUrl);
            await api.downloadBlob(`/exports/stages/${stageId}/pdf?download=true`, filename);
            showToast(filename, 'info');
            return;
        }
        pdfTab.document.open();
        pdfTab.document.write(`<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>${escapeHtml(filename)}</title>
    <style>
        html, body { margin: 0; padding: 0; height: 100%; overflow: hidden; font-family: system-ui, -apple-system, sans-serif; background: #1e293b; }
        .pdf-wrap { display: flex; flex-direction: column; height: 100vh; }
        .pdf-bar { height: 46px; background: #0B3B82; color: #fff; display: flex; align-items: center; justify-content: space-between; padding: 0 16px; border-bottom: 2px solid #F5B800; box-sizing: border-box; flex-shrink: 0; }
        .pdf-name { font-size: 14px; font-weight: 600; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
        .pdf-dl { background: #dc2626; color: #fff; text-decoration: none; font-size: 13px; font-weight: 600; padding: 6px 14px; border-radius: 6px; white-space: nowrap; }
        .pdf-dl:hover { background: #b91c1c; }
        iframe { flex: 1; width: 100%; border: 0; background: #fff; }
    </style>
</head>
<body>
    <div class="pdf-wrap">
        <div class="pdf-bar">
            <span class="pdf-name">${escapeHtml(filename)}</span>
            <a class="pdf-dl" href="${blobUrl}" download="${escapeHtml(filename)}">${escapeHtml(t('student.pdfDownloadConfirm'))}</a>
        </div>
        <iframe src="${blobUrl}" title="${escapeHtml(filename)}"></iframe>
    </div>
</body>
</html>`);
        pdfTab.document.close();
    } catch (err) {
        if (pdfTab && !pdfTab.closed) {
            pdfTab.close();
        }
        showToast(formatApiError(err), 'danger');
    }
}

export function renderObservationCard(o, extraActionsHtml = '') {
    const isCritical = Boolean(o.importante);
    return `
        <div class="milestone-row mb-2 ${isCritical ? 'obs-card-critical' : 'obs-card-normal'}">
            <div class="d-flex justify-content-between align-items-start gap-2 mb-1">
                <div class="d-flex flex-wrap align-items-center gap-2">
                    ${isCritical
                        ? `<span class="badge rounded-pill text-bg-danger"><i class="bi bi-exclamation-triangle-fill me-1"></i>${escapeHtml(t('obs.critical'))}</span>`
                        : `<span class="badge rounded-pill text-bg-secondary bg-opacity-75">${escapeHtml(t('obs.normal'))}</span>`}
                    <small class="text-body-secondary">${o.auteurNomComplet ? `${escapeHtml(o.auteurNomComplet)} • ` : ''}${formatDateTime(o.dateCreation)}</small>
                </div>
                ${extraActionsHtml}
            </div>
            <div class="small fw-semibold">${escapeHtml(o.contenu)}</div>
            ${o.recommandation ? `<div class="small text-primary mt-1">${escapeHtml(o.recommandation)}</div>` : ''}
        </div>
    `;
}

export function renderStatusBadge(statut) {
    const colors = {
        EN_ATTENTE: 'secondary',
        EN_COURS: 'primary',
        VALIDE: 'info',
        TERMINE: 'success',
        ANNULE: 'danger'
    };
    const color = colors[statut] || 'secondary';
    return `<span class="badge text-bg-${color}">${escapeHtml(t(`statut.${statut}`))}</span>`;
}

export function renderStepBadge(statut) {
    const colors = {
        A_FAIRE: 'secondary',
        EN_COURS: 'primary',
        SOUMISE: 'warning',
        VALIDEE: 'success',
        A_REVOIR: 'danger'
    };
    const color = colors[statut] || 'secondary';
    return `<span class="badge text-bg-${color}">${escapeHtml(t(`etape.${statut}`))}</span>`;
}

export function renderMeetingBadge(statut) {
    const colors = {
        PLANIFIEE: 'primary',
        REALISEE: 'success',
        ANNULEE: 'secondary'
    };
    const color = colors[statut] || 'secondary';
    return `<span class="badge text-bg-${color}">${escapeHtml(t(`reunion.${statut}`))}</span>`;
}

export function formatDate(isoDate) {
    if (!isoDate) {
        return '-';
    }
    return String(isoDate).slice(0, 10);
}

export function formatDateTime(isoDateTime) {
    if (!isoDateTime) {
        return '-';
    }
    return String(isoDateTime).replace('T', ' ').slice(0, 16);
}

export function renderPagination(pageData, onPageChange) {
    const totalPages = pageData.totalPages || 0;
    const current = pageData.page || 0;
    const container = document.createElement('div');
    container.className = 'd-flex flex-wrap justify-content-between align-items-center gap-2 mt-3';

    const info = document.createElement('small');
    info.className = 'text-body-secondary';
    info.textContent = `${t('common.total')} : ${pageData.totalElements || 0} | ${t('common.pageOf')} ${totalPages === 0 ? 0 : current + 1} / ${totalPages}`;
    container.appendChild(info);

    const nav = document.createElement('div');
    nav.className = 'btn-group btn-group-sm';

    const prevBtn = document.createElement('button');
    prevBtn.type = 'button';
    prevBtn.className = 'btn btn-outline-secondary';
    prevBtn.textContent = t('common.previous');
    prevBtn.disabled = pageData.first || current <= 0;
    prevBtn.addEventListener('click', () => onPageChange(current - 1));

    const nextBtn = document.createElement('button');
    nextBtn.type = 'button';
    nextBtn.className = 'btn btn-outline-secondary';
    nextBtn.textContent = t('common.next');
    nextBtn.disabled = pageData.last || current + 1 >= totalPages;
    nextBtn.addEventListener('click', () => onPageChange(current + 1));

    nav.appendChild(prevBtn);
    for (let i = 0; i < totalPages; i += 1) {
        const pageBtn = document.createElement('button');
        pageBtn.type = 'button';
        pageBtn.className = `btn ${i === current ? 'btn-primary' : 'btn-outline-secondary'}`;
        pageBtn.textContent = String(i + 1);
        pageBtn.disabled = i === current;
        pageBtn.addEventListener('click', () => onPageChange(i));
        nav.appendChild(pageBtn);
    }
    nav.appendChild(nextBtn);
    container.appendChild(nav);
    return container;
}
