# Check-list Rapport d'Architecture (15–20 pages) — Objectif 20/20

## Répartition recommandée des pages (Cible : 18 pages hors annexes)

| Chapitre | Contenu exact exigé par le sujet | Pages cibles | Références cours M. Zayeni |
|---|---|---|---|
| **Page de garde + Sommaire + Liste des figures** | Logo IIT, titre, Groupe 1 (Moataz Triki, Melek Rekik, Yassin Abida), encadrant M. Mohamed Zayeni, A.U. 2026/2027 | Hors décompte | — |
| **1. Introduction et cahier des charges** | Contexte universitaire, objectifs, 3 acteurs (Admin, Enseignant, Étudiant), exigences fonctionnelles (tableau détaillé + bonus), exigences non fonctionnelles (sécurité, maintenabilité, i18n, portabilité Docker), diagramme de cas d'utilisation commenté | 2,5 – 3 p. | Cours 02, Cours 04 |
| **2. Architecture logicielle** | Style architectural retenu (**Multi-couches + MVC SSR + REST/CSR**), découpage logique (rôle de chaque couche), découpage physique (3 conteneurs Docker), justification comparée (pourquoi multi-couches + couplage faible via interfaces + double rendu SSR/CSR) | 2,5 – 3 p. | Cours 03, Cours 04 |
| **3. Conception UML** | Diagramme de paquetages + Diagrammes de classes par couche (`model`, `service`/`repository`, `controller`/`dto`) + Diagramme de déploiement Docker + 2 Diagrammes de séquence (1 SSR + 1 CSR) — **chacun avec commentaire + justification** | 5 – 6 p. | Cours 04, Cours 05, Atelier 2 & 3 |
| **4. Réalisation technique** | Stack & versions, tableau des endpoints REST + exemples JSON/XML, persistance (choix `JOINED` comparé aux 3 autres stratégies, `@Query` vs Query Methods), validation (`@Valid` / `BindingResult`), gestion globale des erreurs (`@ControllerAdvice` & `@RestControllerAdvice`), sécurité Stateful + JWT, bonus (i18n FR/EN/AR RTL, Stats, PDF/CSV), captures SSR & CSR | 4 – 4,5 p. | Ateliers 3, 4, 5, 6 |
| **5. Collaboration et intégration** | Organisation GitHub, protection de `main`, stratégie de branches par membre, répartition officielle des 3 rôles, tableau/captures des Pull Requests & revues de code, récit illustré d'une résolution réelle de conflit Git | 2 p. | Cahier des charges |
| **6. Tests et déploiement** | Stratégie de tests (JUnit 5, `@DataJpaTest` H2, tests services, tests MockMvc REST), captures résultats `mvn test` + CI GitHub Actions, explication `Dockerfile` multi-stage & `docker-compose.yml`, procédure complète d'installation et lancement | 2 p. | Atelier 1, Cahier des charges |

## Points clés qui font la différence entre 16/20 et 20/20
- Chaque diagramme UML est **lisible en haute définition** et suivi d'un encadré **« Analyse et justification de conception »**.
- Les choix techniques citent explicitement les principes du cours (ex. *Convention over Configuration*, *IoC par constructeur*, *séparation logique métier / présentation*, *faible couplage via interfaces*, *stratégie d'héritage JOINED vs SINGLE_TABLE*, *sécurité Stateful vs Stateless JWT*).
- Les preuves GitHub sont **authentiques** : commits signés par les 3 étudiants, vraies Pull Requests commentées, CI verte, et 1 vrai conflit résolu proprement.
- Le déploiement fonctionne **du premier coup** via un unique `docker compose up --build`.
