# Frontend CSR — Gestion des Stages (IIT — Groupe 1)

Application Client-Side Rendering (HTML5 + Bootstrap 5.3 + Chart.js + JS ES6 modulaire) consommant 100 % de l'API REST Spring Boot (`/api/v1/**`) avec authentification Stateless JWT, support trilingue **FR / EN / AR (+ RTL automatique)** et **Mode Clair / Sombre**.

## Structure

- `index.html` : point d'entrée SPA
- `css/styles.css` : styles personnalisés (KPI, graphiques, thème clair/sombre)
- `js/apiClient.js` : client HTTP centralisé (`Authorization: Bearer <jwt>`, `Accept-Language`, `getXml`)
- `js/i18n.js` & `locales/{fr,en,ar}.json` : internationalisation trilingue + bascule `dir="rtl"`
- `js/theme.js` : gestion du mode Clair / Sombre
- `js/ui.js` : utilitaires UI (toasts, modales, badges, pagination)
- `js/views/` : espaces complets `adminView.js`, `enseignantView.js`, `etudiantView.js`
- `Dockerfile` & `nginx.conf` : conteneurisation Nginx légère (port `80`, mappé sur `3000` dans `docker-compose.yml`)

## Lancement en local (sans Docker)

```powershell
# Depuis frontend-csr/ (port 3000 autorisé par CORS sur le backend)
npx serve -l 3000 .
# ou avec Python :
python -m http.server 3000
```

## Lancement via Docker

```powershell
docker build -t stages-frontend-csr ./frontend-csr
docker run --rm -p 3000:80 stages-frontend-csr
```

Accéder ensuite à : `http://localhost:3000` (avec le backend Spring Boot actif sur `http://localhost:8080`).
