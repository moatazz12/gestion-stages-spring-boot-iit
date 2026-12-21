import { ApiClient } from './apiClient.js';
import { getLanguage, setLanguage, t } from './i18n.js';
import { applyTheme, getTheme, toggleTheme } from './theme.js';

const api = new ApiClient(window.API_BASE_URL || 'http://localhost:8080/api/v1');

const loginSection = document.getElementById('login-section');
const appShellSection = document.getElementById('app-shell-section');
const logoutBtn = document.getElementById('logout-btn');
const loginForm = document.getElementById('login-form');
const emailInput = document.getElementById('email-input');
const passwordInput = document.getElementById('password-input');
const userFullname = document.getElementById('user-fullname');
const userRoleBadge = document.getElementById('user-role-badge');
const themeToggleBtn = document.getElementById('theme-toggle-btn');
const themeIcon = document.getElementById('theme-icon');

function showToast(message, variant = 'primary') {
    const toastEl = document.getElementById('app-toast');
    const toastBody = document.getElementById('app-toast-body');
    toastEl.className = `toast align-items-center text-bg-${variant} border-0`;
    toastBody.textContent = message;
    bootstrap.Toast.getOrCreateInstance(toastEl).show();
}

function updateThemeIcon(theme) {
    themeIcon.className = theme === 'dark' ? 'bi bi-sun-fill' : 'bi bi-moon-stars-fill';
    themeToggleBtn.setAttribute('title', t(theme === 'dark' ? 'theme.light' : 'theme.dark'));
}

function updateLangButtons(activeLang) {
    document.querySelectorAll('.lang-btn').forEach((btn) => {
        const isActive = btn.dataset.lang === activeLang;
        btn.classList.toggle('active', isActive);
    });
}

function renderView() {
    if (api.isAuthenticated()) {
        const user = api.getUser() || {};
        loginSection.classList.add('d-none');
        appShellSection.classList.remove('d-none');
        logoutBtn.classList.remove('d-none');
        userFullname.textContent = `${user.prenom || ''} ${user.nom || ''}`.trim() || user.email || '';
        userRoleBadge.textContent = Array.isArray(user.roles) ? user.roles.join(', ') : '';
    } else {
        loginSection.classList.remove('d-none');
        appShellSection.classList.add('d-none');
        logoutBtn.classList.add('d-none');
    }
}

async function init() {
    const currentTheme = applyTheme(getTheme());
    const currentLang = await setLanguage(getLanguage());
    updateLangButtons(currentLang);
    updateThemeIcon(currentTheme);

    api.onUnauthorized = () => {
        renderView();
        showToast(t('auth.login.sessionExpired'), 'warning');
    };

    document.querySelectorAll('.lang-btn').forEach((btn) => {
        btn.addEventListener('click', async () => {
            const lang = await setLanguage(btn.dataset.lang);
            updateLangButtons(lang);
            updateThemeIcon(getTheme());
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
        renderView();
    });

    loginForm.addEventListener('submit', async (event) => {
        event.preventDefault();
        try {
            await api.authenticate(emailInput.value.trim(), passwordInput.value);
            showToast(t('auth.login.success'), 'success');
            renderView();
        } catch (err) {
            showToast(err.message || t('auth.login.error'), 'danger');
        }
    });

    renderView();
}

init();
