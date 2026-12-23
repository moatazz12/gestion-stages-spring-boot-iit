# Image légère Nginx pour servir l'application CSR découplée (port 80 -> exposé sur 3000 dans docker-compose.yml)
FROM nginx:1.27-alpine

# Configuration Nginx avec fallback SPA
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Copie des fichiers statiques de l'application CSR (HTML, CSS, JS ES6, dictionnaires i18n FR/EN/AR)
COPY index.html /usr/share/nginx/html/index.html
COPY css/ /usr/share/nginx/html/css/
COPY js/ /usr/share/nginx/html/js/
COPY locales/ /usr/share/nginx/html/locales/
COPY images/ /usr/share/nginx/html/images/
COPY videos/ /usr/share/nginx/html/videos/

# En mode Docker Compose, le CSR appelle /api/v1 via le reverse proxy Nginx interne (backend:8080)
RUN printf 'window.API_BASE_URL = "/api/v1";\n' > /usr/share/nginx/html/config.js

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
