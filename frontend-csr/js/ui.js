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
    nav.appendChild(nextBtn);
    container.appendChild(nav);
    return container;
}
