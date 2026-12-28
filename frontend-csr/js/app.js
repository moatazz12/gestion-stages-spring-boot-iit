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
const registerForm = document.getElementById('register-form');
const loginPanel = document.getElementById('login-panel');
const registerPanel = document.getElementById('register-panel');
const authTabLogin = document.getElementById('auth-tab-login');
const authTabRegister = document.getElementById('auth-tab-register');
const goToRegisterBtn = document.getElementById('go-to-register-btn');
const goToLoginBtn = document.getElementById('go-to-login-btn');
const loginSubmitBtn = document.getElementById('login-submit-btn');
const registerSubmitBtn = document.getElementById('register-submit-btn');
const emailInput = document.getElementById('email-input');
const passwordInput = document.getElementById('password-input');
const themeToggleBtn = document.getElementById('theme-toggle-btn');
const themeIcon = document.getElementById('theme-icon');

let activeTab = null;

function setButtonLoading(button, isLoading) {
    if (!button) return;
    if (isLoading) {
        if (!button.dataset.originalHtml) {
            button.dataset.originalHtml = button.innerHTML;
        }
        button.disabled = true;
        button.innerHTML = `<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>${escapeHtml(t('common.loading'))}`;
    } else {
        button.disabled = false;
        if (button.dataset.originalHtml) {
            button.innerHTML = button.dataset.originalHtml;
            delete button.dataset.originalHtml;
        }
    }
}

function getHashRoute() {
    return (window.location.hash || '').replace(/^#/, '').trim();
}

function syncHash(route, replace = false) {
    const target = `#${route}`;
    if (replace) {
        if (window.location.hash !== target) {
            window.history.replaceState(null, '', target);
        }
        return;
    }
    if (window.location.hash !== target) {
        window.location.hash = target;
    }
}

function switchAuthMode(mode, updateUrl = true) {
    const isRegister = mode === 'register';
    if (loginPanel) loginPanel.classList.toggle('d-none', isRegister);
    if (registerPanel) registerPanel.classList.toggle('d-none', !isRegister);
    if (authTabLogin) authTabLogin.classList.toggle('active', !isRegister);
    if (authTabRegister) authTabRegister.classList.toggle('active', isRegister);
    if (updateUrl && !api.isAuthenticated()) {
        syncHash(isRegister ? 'register' : 'login', true);
    }
    if (isRegister) {
        const regNom = document.getElementById('reg-nom');
        if (regNom) regNom.focus();
    } else if (emailInput) {
        emailInput.focus();
    }
}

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
    const hashTab = getHashRoute();
    if (tabs.some((tb) => tb.id === hashTab)) {
        activeTab = hashTab;
    } else if (!activeTab || !tabs.some((tb) => tb.id === activeTab)) {
        activeTab = tabs[0].id;
    }
    syncHash(activeTab, true);

    roleNavTabs.innerHTML = tabs.map((tb) => `
        <li class="nav-item">
            <button type="button" class="nav-link ${tb.id === activeTab ? 'active' : ''}" data-tab="${tb.id}">
                <i class="bi ${tb.icon} me-1"></i>${escapeHtml(t(tb.labelKey))}
            </button>
        </li>
    `).join('');

    roleNavTabs.querySelectorAll('button[data-tab]').forEach((btn) => {
        btn.addEventListener('click', () => {
            const nextTab = btn.dataset.tab;
            if (nextTab === activeTab) return;
            activeTab = nextTab;
            syncHash(nextTab, false);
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
        switchAuthMode(getHashRoute() === 'register' ? 'register' : 'login', true);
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

    if (authTabLogin) authTabLogin.addEventListener('click', () => switchAuthMode('login'));
    if (authTabRegister) authTabRegister.addEventListener('click', () => switchAuthMode('register'));
    if (goToRegisterBtn) goToRegisterBtn.addEventListener('click', () => switchAuthMode('register'));
    if (goToLoginBtn) goToLoginBtn.addEventListener('click', () => switchAuthMode('login'));

    logoutBtn.addEventListener('click', () => {
        api.logout();
        syncHash('login', true);
        renderApp();
    });

    loginForm.addEventListener('submit', async (event) => {
        event.preventDefault();
        loginForm.classList.add('was-validated');
        if (!loginForm.checkValidity()) {
            loginForm.reportValidity();
            return;
        }
        setButtonLoading(loginSubmitBtn, true);
        try {
            await api.authenticate(emailInput.value.trim(), passwordInput.value);
            loginForm.classList.remove('was-validated');
            showToast(t('auth.login.success'), 'success');
            await renderApp();
        } catch (err) {
            showToast(formatApiError(err) || t('auth.login.error'), 'danger');
        } finally {
            setButtonLoading(loginSubmitBtn, false);
        }
    });

    registerForm.addEventListener('submit', async (event) => {
        event.preventDefault();
        registerForm.classList.add('was-validated');
        if (!registerForm.checkValidity()) {
            registerForm.reportValidity();
            return;
        }
        const payload = {
            nom: document.getElementById('reg-nom').value.trim(),
            prenom: document.getElementById('reg-prenom').value.trim(),
            email: document.getElementById('reg-email').value.trim(),
            motDePasse: document.getElementById('reg-password').value,
            numeroCarte: document.getElementById('reg-carte').value.trim(),
            filiere: document.getElementById('reg-filiere').value.trim(),
            niveau: document.getElementById('reg-niveau').value.trim(),
            promotion: document.getElementById('reg-promotion').value.trim(),
            telephone: document.getElementById('reg-telephone').value.trim()
        };
        setButtonLoading(registerSubmitBtn, true);
        try {
            await api.register(payload);
            registerForm.reset();
            registerForm.classList.remove('was-validated');
            showToast(t('auth.register.success'), 'success');
            await renderApp();
        } catch (err) {
            showToast(formatApiError(err), 'danger');
        } finally {
            setButtonLoading(registerSubmitBtn, false);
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

    // Canvas video renderer (0 bouton navigateur PiP / avance rapide)
    const heroCanvas = document.getElementById('heroCanvas');
    const heroVideo = document.getElementById('heroVideoSrc');
    if (heroCanvas && heroVideo) {
        const ctx = heroCanvas.getContext('2d');
        const drawCover = () => {
            if (heroVideo.readyState >= 2 && heroVideo.videoWidth > 0) {
                const cw = heroCanvas.clientWidth || 420;
                const ch = heroCanvas.clientHeight || 205;
                const dpr = Math.min(window.devicePixelRatio || 1, 3);
                const tw = Math.round(cw * dpr);
                const th = Math.round(ch * dpr);
                if (heroCanvas.width !== tw || heroCanvas.height !== th) {
                    heroCanvas.width = tw;
                    heroCanvas.height = th;
                }
                ctx.imageSmoothingEnabled = true;
                ctx.imageSmoothingQuality = 'high';
                const vr = heroVideo.videoWidth / heroVideo.videoHeight;
                const cr = tw / th;
                let sx = 0, sy = 0, sw = heroVideo.videoWidth, sh = heroVideo.videoHeight;
                if (vr > cr) {
                    sw = heroVideo.videoHeight * cr;
                    sx = (heroVideo.videoWidth - sw) / 2;
                } else {
                    sh = heroVideo.videoWidth / cr;
                    sy = (heroVideo.videoHeight - sh) / 2;
                }
                ctx.drawImage(heroVideo, sx, sy, sw, sh, 0, 0, tw, th);
            }
            if (!heroVideo.paused && !heroVideo.ended) {
                requestAnimationFrame(drawCover);
            }
        };
        heroVideo.addEventListener('play', () => requestAnimationFrame(drawCover));
        heroVideo.play().catch(() => {});
    }

    // Synchronisation automatique au retour sur l'onglet
    let hiddenAt = 0;
    document.addEventListener('visibilitychange', () => {
        if (document.hidden) {
            hiddenAt = Date.now();
        } else if (api.isAuthenticated() && hiddenAt && (Date.now() - hiddenAt) > 3000) {
            const modalOpen = Boolean(document.querySelector('.modal.show'));
            const activeTag = (document.activeElement && document.activeElement.tagName) || '';
            const editing = activeTag === 'INPUT' || activeTag === 'TEXTAREA' || activeTag === 'SELECT';
            if (!modalOpen && !editing) {
                renderActiveWorkspace();
            }
            hiddenAt = 0;
        }
    });

    // Garde-fou navigation historique (bouton Retour/Avancer du navigateur)
    window.addEventListener('hashchange', () => {
        const route = getHashRoute();
        if (api.isAuthenticated()) {
            const tabs = getTabsForRole(getUserRole(api.getUser()));
            if (tabs.some((tb) => tb.id === route)) {
                if (route !== activeTab) {
                    activeTab = route;
                    renderActiveWorkspace();
                }
            } else {
                const fallbackTab = (activeTab && tabs.some((tb) => tb.id === activeTab)) ? activeTab : tabs[0].id;
                syncHash(fallbackTab, true);
            }
        } else if (route === 'register') {
            switchAuthMode('register', false);
        } else {
            syncHash('login', true);
            switchAuthMode('login', false);
        }
    });

    // Protection contre le cache arrière du navigateur (bfcache)
    window.addEventListener('pageshow', (event) => {
        if (event.persisted) {
            renderApp();
        }
    });

    // Synchronisation connexion/déconnexion entre onglets du navigateur
    window.addEventListener('storage', (event) => {
        if (event.key === 'jwt_token') {
            renderApp();
        }
    });

    await renderApp();
}

init();
