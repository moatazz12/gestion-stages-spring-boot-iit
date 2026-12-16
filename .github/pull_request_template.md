## Description de la Pull Request

- **Membre / Rôle** : [ ] Moataz Triki (Étudiant 3 — Métier/JPA/Docker) | [ ] Melek Rekik (Étudiant 1 — SSR) | [ ] Yassin Abida (Étudiant 2 — REST/CSR)
- **Branche** : `feat/...`
- **Issue liée** : Closes #
- **Approbateur requis** : `@moatazz12` (assigné automatiquement via `CODEOWNERS`)

### Résumé des modifications
- 

## Check-list Qualité (Objectif 20/20 — M. Mohamed Zayeni)

- [ ] Architecture multi-couches respectée (`Controller → I...Service → Repository → Entity`)
- [ ] Aucun `Repository` injecté dans un contrôleur ; aucune `@Entity` retournée directement en REST
- [ ] Injection de dépendances par constructeur (`private final`)
- [ ] Respect de mon périmètre de fichiers (aucune modification non coordonnée hors périmètre)
- [ ] Validation (`@Valid`) et gestion des erreurs vérifiées
- [ ] Support trilingue **FR / EN / AR (RTL)** mis à jour (si UI / messages modifiés)
- [ ] `mvn clean test` exécuté localement et **100 % vert**
- [ ] Code clair, commenté si utile, et 100 % explicable en soutenance
