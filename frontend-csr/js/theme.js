/**
 * Gestionnaire de thème Clair / Sombre basé sur Bootstrap 5.3 (data-bs-theme).
 */
export function getTheme() {
    const saved = localStorage.getItem('theme') || 'light';
    return saved === 'dark' ? 'dark' : 'light';
}

export function applyTheme(theme) {
    const target = theme === 'dark' ? 'dark' : 'light';
    localStorage.setItem('theme', target);
    document.documentElement.setAttribute('data-bs-theme', target);
    return target;
}

export function toggleTheme() {
    const next = getTheme() === 'dark' ? 'light' : 'dark';
    return applyTheme(next);
}
