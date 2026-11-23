# Interface CSR (`frontend-csr/`) — Étudiant 2 : Yassin Abida

Ce dossier est réservé à l'interface **Client-Side Rendering (CSR)** qui consomme l'API REST Spring Boot (`/api/v1/**`) via HTTP + authentification Stateless **JWT**.

## Guide complet
- Agent dédié : `.agents/agents/etudiant2-rest-csr-yassin.md`
- Skill & étapes : `.agents/skills/dev-api-rest-csr/SKILL.md`
- Contrat API REST : `.agents/skills/dev-api-rest-csr/references/contrat-api-rest.md`
- Support trilingue FR / EN / AR (RTL) : `.agents/skills/bonus-i18n-trilingue/SKILL.md`

## Choix technologique recommandé
- **Option recommandée** : React + Vite (style *CBA*, Cours 04) servi par Nginx dans Docker Compose (`port 3000:80`).
- **Alternative légère** : HTML5 + Bootstrap 5 + JavaScript ES6 (`fetch` API) servi par Nginx (`port 3000:80`).
