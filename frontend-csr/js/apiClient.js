import { getLanguage } from './i18n.js';

/**
 * Client HTTP centralisé pour consommer l'API REST Spring Boot (/api/v1/**)
 * avec authentification Stateless JWT (Atelier 6 Partie 2).
 */
export class ApiClient {

    constructor(baseUrl = 'http://localhost:8080/api/v1') {
        this.baseUrl = baseUrl;
        this.onUnauthorized = null;
    }

    getToken() {
        return localStorage.getItem('jwt_token');
    }

    getUser() {
        const raw = localStorage.getItem('jwt_user');
        if (!raw) {
            return null;
        }
        try {
            return JSON.parse(raw);
        } catch {
            return null;
        }
    }

    isAuthenticated() {
        return Boolean(this.getToken());
    }

    logout() {
        localStorage.removeItem('jwt_token');
        localStorage.removeItem('jwt_user');
    }

    async authenticate(email, motDePasse) {
        const data = await this.request('POST', '/auth/login', { email, motDePasse }, false);
        if (data && data.token) {
            localStorage.setItem('jwt_token', data.token);
            localStorage.setItem('jwt_user', JSON.stringify(data.user || {}));
        }
        return data;
    }

    async register(etudiantPayload) {
        const data = await this.request('POST', '/auth/register', etudiantPayload, false);
        if (data && data.token) {
            localStorage.setItem('jwt_token', data.token);
            localStorage.setItem('jwt_user', JSON.stringify(data.user || {}));
        }
        return data;
    }

    get(endpoint) {
        return this.request('GET', endpoint);
    }

    post(endpoint, body) {
        return this.request('POST', endpoint, body);
    }

    put(endpoint, body) {
        return this.request('PUT', endpoint, body);
    }

    patch(endpoint, body) {
        return this.request('PATCH', endpoint, body);
    }

    del(endpoint) {
        return this.request('DELETE', endpoint);
    }

    async postFormData(endpoint, formData) {
        const headers = {
            'Accept': 'application/json',
            'Accept-Language': getLanguage()
        };
        const token = this.getToken();
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }
        const response = await fetch(`${this.baseUrl}${endpoint}`, {
            method: 'POST',
            headers,
            body: formData
        });
        if (response.status === 401) {
            this.logout();
            if (typeof this.onUnauthorized === 'function') {
                this.onUnauthorized();
            }
        }
        const text = await response.text();
        let payload = null;
        if (text) {
            try {
                payload = JSON.parse(text);
            } catch {
                payload = { message: text };
            }
        }
        if (!response.ok) {
            const errMsg = (payload && payload.message) ? payload.message : `HTTP ${response.status}`;
            const error = new Error(errMsg);
            error.status = response.status;
            error.payload = payload;
            throw error;
        }
        return payload;
    }

    extractFilename(response, fallback) {
        const disposition = response.headers.get('Content-Disposition') || '';
        const match = disposition.match(/filename="([^"]+)"/i) || disposition.match(/filename=([^;\s]+)/i);
        return (match && match[1]) ? match[1].trim() : fallback;
    }

    async downloadBlob(endpoint, fallbackFilename = 'export') {
        const headers = {
            'Accept-Language': getLanguage()
        };
        const token = this.getToken();
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }
        const response = await fetch(`${this.baseUrl}${endpoint}`, { method: 'GET', headers });
        if (response.status === 401) {
            this.logout();
            if (typeof this.onUnauthorized === 'function') {
                this.onUnauthorized();
            }
        }
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }
        const filename = this.extractFilename(response, fallbackFilename);
        const blob = await response.blob();
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = filename;
        document.body.appendChild(link);
        link.click();
        link.remove();
        setTimeout(() => window.URL.revokeObjectURL(url), 1000);
    }

    async fetchBlobWithFilename(endpoint, fallbackFilename = 'document.pdf') {
        const headers = {
            'Accept-Language': getLanguage()
        };
        const token = this.getToken();
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }
        const response = await fetch(`${this.baseUrl}${endpoint}`, { method: 'GET', headers });
        if (response.status === 401) {
            this.logout();
            if (typeof this.onUnauthorized === 'function') {
                this.onUnauthorized();
            }
        }
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }
        const filename = this.extractFilename(response, fallbackFilename);
        const blob = await response.blob();
        return {
            blobUrl: window.URL.createObjectURL(blob),
            filename
        };
    }

    async fetchBlobUrl(endpoint) {
        const result = await this.fetchBlobWithFilename(endpoint, 'document.pdf');
        return result.blobUrl;
    }

    async getXml(endpoint) {
        const headers = {
            'Accept': 'application/xml',
            'Accept-Language': getLanguage()
        };
        const token = this.getToken();
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }
        const response = await fetch(`${this.baseUrl}${endpoint}`, { method: 'GET', headers });
        if (response.status === 401) {
            this.logout();
            if (typeof this.onUnauthorized === 'function') {
                this.onUnauthorized();
            }
        }
        const text = await response.text();
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }
        return text;
    }

    async request(method, endpoint, body = null, sendAuth = true) {
        const headers = {
            'Accept': 'application/json',
            'Accept-Language': getLanguage()
        };

        if (body !== null) {
            headers['Content-Type'] = 'application/json';
        }

        const token = this.getToken();
        if (sendAuth && token) {
            headers['Authorization'] = `Bearer ${token}`;
        }

        const options = { method, headers };
        if (body !== null) {
            options.body = JSON.stringify(body);
        }

        const response = await fetch(`${this.baseUrl}${endpoint}`, options);

        if (response.status === 401 && sendAuth) {
            this.logout();
            if (typeof this.onUnauthorized === 'function') {
                this.onUnauthorized();
            }
        }

        if (response.status === 204) {
            return null;
        }

        const text = await response.text();
        let payload = null;
        if (text) {
            try {
                payload = JSON.parse(text);
            } catch {
                payload = { message: text };
            }
        }

        if (!response.ok) {
            const errMsg = (payload && payload.message) ? payload.message : `HTTP ${response.status}`;
            const error = new Error(errMsg);
            error.status = response.status;
            error.payload = payload;
            throw error;
        }

        return payload;
    }
}
