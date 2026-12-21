import { ApiClient } from './apiClient.js';
import { getLanguage, setLanguage, t } from './i18n.js';
import { applyTheme, getTheme, toggleTheme } from './theme.js';
import { escapeHtml, formatApiError, showToast } from './ui.js';
import { renderAdminTab } from './views/adminView.js';
import { renderEnseignantTab } from './views/enseignantView.js';
import { renderEtudiantView } from './views/etudiantView.js';

const api = new ApiClient(window.API_BASE_URL || 'http://localhost:8080/api/v1');

const loginSection = document.getElementById('login-section');
const appShellSection = document.getElementById('app-shell-section');
const roleNavTabs = document.getElementById('role-nav-tabs');
const workspaceContent = document.getElementById('workspace-content');
const navUserPill = document.getElementById('nav-user-pill');
const logoutBtn = document.getElementById('logout-btn');
const loginForm = document.getElementById('login-form');
const emailInput = document.getElementById('email-input');
const passwordInput = document.getElementById('password-input');
const themeToggleBtn = document.getElementById('theme-toggle-btn');
const themeIcon = document.getElementById('theme-icon');

let activeTab = null;

function getUserRole(user) {
    const roles = Array.isArray(user?.roles) ? user.roles : [];
    if (roles.includes('ROLE_ADMIN')) return 'ROLE_ADMIN';
    if (roles.includes('ROLE_ENSEIGNANT')) return 'ROLE_ENSEIGNANT';
    if (roles.includes('ROLE_ETUDIANT')) return 'ROLE_ETUDIANT';
    return null;
}

function getTabsForRole(role) {
    if (role === 'ROLE_ADMIN') {
        return [
            { id: 'dashboard', icon: 'bi-speedometer2', labelKey: 'nav.dashboard' },
            { id: 'stages', icon: 'bi-briefcase-fill', labelKey: 'nav.stages' },
            { id: 'etudiants', icon: 'bi-people-fill', labelKey: 'nav.etudiants' },
            { id: 'enseignants', icon: 'bi-person-badge-fill', labelKey: 'nav.enseignants' },
            { id: 'entreprises', icon: 'bi-building-fill', labelKey: 'nav.entreprises' }
        ];
    }
    if (role === 'ROLE_ENSEIGNANT') {
        return [
            { id: 'stagiaires', icon: 'bi-people-fill', labelKey: 'nav.mesEtudiants' },
            { id: 'reunions', icon: 'bi-calendar-event-fill', labelKey: 'nav.reunions' }
        ];
    }
    return [
        { id: 'mon-stage', icon: 'bi-mortarboard-fill', labelKey: 'nav.monStage' }
    ];
}

function updateThemeIcon(theme) {
    themeIcon.className = theme === 'dark' ? 'bi bi-sun-fill' : 'bi bi-moon-stars-fill';
    themeToggleBtn.setAttribute('title', t(theme === 'dark' ? 'theme.light' : 'theme.dark'));
}

function updateLangButtons(activeLang) {
    document.querySelectorAll('.lang-btn').forEach((btn) => {
        btn.classList.toggle('active', btn.dataset.lang === activeLang);
    });
}

async function renderActiveWorkspace() {
    const user = api.getUser();
    const role = getUserRole(user);
    const tabs = getTabsForRole(role);
    if (!activeTab || !tabs.some((tb) => tb.id === activeTab)) {
        activeTab = tabs[0].id;
    }

    roleNavTabs.innerHTML = tabs.map((tb) => `
        <li class="nav-item">
            <button type="button" class="nav-link ${tb.id === activeTab ? 'active' : ''}" data-tab="${tb.id}">
                <i class="bi ${tb.icon} me-1"></i>${escapeHtml(t(tb.labelKey))}
            </button>
        </li>
    `).join('');

    roleNavTabs.querySelectorAll('button[data-tab]').forEach((btn) => {
        btn.addEventListener('click', () => {
            activeTab = btn.dataset.tab;
            renderActiveWorkspace();
        });
    });

    if (role === 'ROLE_ADMIN') {
        await renderAdminTab(api, workspaceContent, activeTab);
    } else if (role === 'ROLE_ENSEIGNANT') {
        await renderEnseignantTab(api, workspaceContent, activeTab);
    } else {
        await renderEtudiantView(api, workspaceContent);
    }
}

async function renderApp() {
    if (api.isAuthenticated()) {
        const user = api.getUser() || {};
        loginSection.classList.add('d-none');
        appShellSection.classList.remove('d-none');
        logoutBtn.classList.remove('d-none');
        navUserPill.classList.remove('d-none');
        const fullName = `${user.prenom || ''} ${user.nom || ''}`.trim() || user.email || '';
        navUserPill.textContent = fullName;
        await renderActiveWorkspace();
    } else {
        activeTab = null;
        loginSection.classList.remove('d-none');
        appShellSection.classList.add('d-none');
        logoutBtn.classList.add('d-none');
        navUserPill.classList.add('d-none');
        workspaceContent.innerHTML = '';
    }
}

async function init() {
    const currentTheme = applyTheme(getTheme());
    const currentLang = await setLanguage(getLanguage());
    updateLangButtons(currentLang);
    updateThemeIcon(currentTheme);

    api.onUnauthorized = () => {
        renderApp();
        showToast(t('auth.login.sessionExpired'), 'warning');
    };

    document.querySelectorAll('.lang-btn').forEach((btn) => {
        btn.addEventListener('click', async () => {
            const lang = await setLanguage(btn.dataset.lang);
            updateLangButtons(lang);
            updateThemeIcon(getTheme());
            if (api.isAuthenticated()) {
                renderActiveWorkspace();
            }
        });
    });

    themeToggleBtn.addEventListener('click', () => {
        const nextTheme = toggleTheme();
        updateThemeIcon(nextTheme);
    });

    document.querySelectorAll('.demo-chip').forEach((chip) => {
        chip.addEventListener('click', () => {
            emailInput.value = chip.dataset.email;
            passwordInput.value = chip.dataset.pass;
        });
    });

    logoutBtn.addEventListener('click', () => {
        api.logout();
        renderApp();
    });

    loginForm.addEventListener('submit', async (event) => {
        event.preventDefault();
        try {
            await api.authenticate(emailInput.value.trim(), passwordInput.value);
            showToast(t('auth.login.success'), 'success');
            await renderApp();
        } catch (err) {
            showToast(formatApiError(err) || t('auth.login.error'), 'danger');
        }
    });

    // Rafraîchit le profil /api/v1/auth/me si un jeton existe déjà
    if (api.isAuthenticated()) {
        try {
            const me = await api.get('/auth/me');
            if (me) {
                localStorage.setItem('jwt_user', JSON.stringify(me));
            }
        } catch {
            api.logout();
        }
    }

    await renderApp();
}

init();
