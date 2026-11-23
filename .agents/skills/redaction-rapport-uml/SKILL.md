---
name: redaction-rapport-uml
description: >-
  Procédure pour produire les diagrammes UML commentés (style M. Mohamed Zayeni :
  paquetages, classes par couche, déploiement Docker, séquences SSR et CSR), rédiger
  le rapport d'architecture de 15 à 20 pages et préparer le scénario de la vidéo de présentation.
  À utiliser lors de la phase documentation, modélisation UML ou préparation de la soutenance.
---

# Skill : Rédaction du Rapport d'Architecture (15–20 pages), UML & Vidéo

Consulter impérativement la grille complète et le plan détaillé dans [checklist-rapport-20-sur-20.md](./references/checklist-rapport-20-sur-20.md).

## Étapes d'exécution

1. **Générer les sources UML dans `rapport/uml/`** (en PlantUML `.puml` et/ou Mermaid `.mmd` pour export haute résolution PNG/SVG) :
   - `01-diagramme-cas-utilisation.puml` (3 acteurs : Administrateur pédagogique, Enseignant encadrant, Étudiant stagiaire).
   - `02-diagramme-paquetages.puml` (couches `controller.mvc`, `controller.rest`, `dto`, `service`, `repository`, `model`, `security`, `config`, `exception` + dépendances strictes).
   - `03-diagramme-classes-model.puml` (héritage `JOINED` `Utilisateur` + toutes les relations `1-1`, `1-N`, `N-N`, multiplicités et stéréotypes `<<entity>>`).
   - `04-diagramme-classes-service-repo.puml` (interfaces `<<interface>>` + implémentations `<<service>>` + `<<repository>>`, style exact Atelier 2 & 3).
   - `05-diagramme-classes-web-rest-dto.puml` (contrôleurs MVC, contrôleurs REST et DTOs).
   - `06-diagramme-deploiement.puml` (Navigateur Client ↔ Conteneur `frontend-csr` Nginx `:3000` ↔ Conteneur `backend` Spring Boot / Tomcat embarqué `:8080` ↔ Conteneur `mysql` 8.0 `:3306` + Volume persistant).
   - `07-sequence-ssr.puml` (ex. Validation d'une étape par l'enseignant via formulaire Thymeleaf + CSRF + Service + JPA + redirection).
   - `08-sequence-csr.puml` (ex. Connexion JWT puis dépôt de livrable par l'étudiant via CSR `fetch` → `JwtAuthenticationFilter` → `RestController` → DTO → Service → JSON `201 Created`).
2. **Appliquer la règle rouge du sujet** : sous **chaque** diagramme, rédiger un paragraphe structuré :
   - *Lecture du diagramme* (ce qu'il représente concrètement).
   - *Justification architecturale* (pourquoi cette conception a été retenue face aux alternatives vues dans les Cours 04 et 05).
3. **Rédiger les 6 chapitres imposés** (cible : **17 à 19 pages hors annexes**, police lisible, captures propres SSR + CSR + Swagger + GitHub PRs + `docker compose ps` + résultats `mvn test`).
4. **Préparer le script vidéo (5 à 7 minutes max, fluide, réparti entre les 3 membres)** :
   - Minute 0:00–1:00 : Présentation Groupe 1, architecture globale, démarrage `docker compose up`.
   - Minute 1:00–2:30 (Moataz) : Modèle JPA, tests `mvn test`, sécurité duale & Docker.
   - Minute 2:30–4:15 (Melek) : Démo complète SSR Thymeleaf (Admin + Affectation + Statistiques + Enseignant + Étudiant + bascule **FR → EN → AR RTL** + Export PDF).
   - Minute 4:15–6:00 (Yassin) : Démo Swagger UI + négociations JSON/XML + démo complète **CSR** avec authentification JWT + i18n FR/EN/AR.
   - Minute 6:00–6:30 : Conclusion sur le dépôt GitHub (branches, PRs, CI verte) et bilan pédagogique.
