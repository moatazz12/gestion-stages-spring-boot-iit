/**
 * Gestionnaire d'internationalisation trilingue (FR / EN / AR avec bascule RTL automatique).
 */
const SUPPORTED_LANGS = ['fr', 'en', 'ar'];
const BOOTSTRAP_LTR = 'https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css';
const BOOTSTRAP_RTL = 'https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.rtl.min.css';

let currentDict = {};

export function getLanguage() {
    const saved = localStorage.getItem('lang') || 'fr';
    return SUPPORTED_LANGS.includes(saved) ? saved : 'fr';
}

export function t(key) {
    const parts = key.split('.');
    let value = currentDict;
    for (const part of parts) {
        if (value && Object.prototype.hasOwnProperty.call(value, part)) {
            value = value[part];
        } else {
            return key;
        }
    }
    return typeof value === 'string' ? value : key;
}

export async function setLanguage(lang) {
    const targetLang = SUPPORTED_LANGS.includes(lang) ? lang : 'fr';
    localStorage.setItem('lang', targetLang);

    // Mise à jour de l'attribut lang et de la direction LTR/RTL
    document.documentElement.lang = targetLang;
    document.documentElement.dir = targetLang === 'ar' ? 'rtl' : 'ltr';

    // Bascule Bootstrap LTR / RTL
    const bsLink = document.getElementById('bootstrap-css');
    if (bsLink) {
        bsLink.href = targetLang === 'ar' ? BOOTSTRAP_RTL : BOOTSTRAP_LTR;
    }

    const response = await fetch(`./locales/${targetLang}.json`);
    if (response.ok) {
        currentDict = await response.json();
        applyTranslations();
    }

    return targetLang;
}

export function applyTranslations() {
    document.querySelectorAll('[data-i18n]').forEach((el) => {
        const key = el.getAttribute('data-i18n');
        el.textContent = t(key);
    });

    document.querySelectorAll('[data-i18n-placeholder]').forEach((el) => {
        const key = el.getAttribute('data-i18n-placeholder');
        el.setAttribute('placeholder', t(key));
    });

    document.querySelectorAll('[data-i18n-title]').forEach((el) => {
        const key = el.getAttribute('data-i18n-title');
        el.setAttribute('title', t(key));
    });
}
